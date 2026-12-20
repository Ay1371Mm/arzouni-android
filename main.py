"""Arzouni API starter. Uses only authorized seller-submitted price feeds."""
from fastapi import FastAPI, HTTPException, Header, Query
from fastapi.responses import FileResponse, RedirectResponse, Response
from fastapi import Request
import csv, io
from pydantic import BaseModel, HttpUrl, Field
from typing import Optional, List
import sqlite3, os, time

DB = os.getenv('ARZOUNI_DB', 'arzouni.db')
FEED_TOKEN = os.getenv('ARZOUNI_FEED_TOKEN', '')
ADMIN_TOKEN = os.getenv('ARZOUNI_ADMIN_TOKEN', '')
app = FastAPI(title='Arzouni API', version='0.7.0', description='Nationwide product and offer comparison API')
STATIC = os.path.join(os.path.dirname(__file__), 'static')

@app.get('/', include_in_schema=False)
def home(): return RedirectResponse('/seller')

@app.get('/seller', include_in_schema=False)
def seller_panel(): return FileResponse(os.path.join(STATIC, 'seller.html'))

@app.get('/admin', include_in_schema=False)
def admin_panel(): return FileResponse(os.path.join(STATIC, 'admin.html'))
PROVINCES = ['آذربایجان شرقی','آذربایجان غربی','اردبیل','اصفهان','البرز','ایلام','بوشهر','تهران','چهارمحال و بختیاری','خراسان جنوبی','خراسان رضوی','خراسان شمالی','خوزستان','زنجان','سمنان','سیستان و بلوچستان','فارس','قزوین','قم','کردستان','کرمان','کرمانشاه','کهگیلویه و بویراحمد','گلستان','گیلان','لرستان','مازندران','مرکزی','هرمزگان','همدان','یزد']

def db():
    c=sqlite3.connect(DB); c.row_factory=sqlite3.Row
    c.executescript('''
    CREATE TABLE IF NOT EXISTS stores(id INTEGER PRIMARY KEY, name TEXT NOT NULL, province TEXT NOT NULL, city TEXT NOT NULL, address TEXT, phone TEXT, website TEXT, status TEXT NOT NULL DEFAULT 'pending', created_at INTEGER NOT NULL);
    CREATE TABLE IF NOT EXISTS products(id INTEGER PRIMARY KEY, title TEXT NOT NULL, brand TEXT, model TEXT, category TEXT, barcode TEXT, created_at INTEGER NOT NULL);
    CREATE TABLE IF NOT EXISTS offers(id INTEGER PRIMARY KEY, product_id INTEGER NOT NULL, store_id INTEGER NOT NULL, price_toman INTEGER NOT NULL, shipping_toman INTEGER NOT NULL DEFAULT 0, in_stock INTEGER NOT NULL DEFAULT 1, product_url TEXT NOT NULL, updated_at INTEGER NOT NULL, FOREIGN KEY(product_id) REFERENCES products(id), FOREIGN KEY(store_id) REFERENCES stores(id));
    CREATE INDEX IF NOT EXISTS ix_offers_product ON offers(product_id, updated_at);
    '''); return c

class StoreIn(BaseModel):
    name:str; province:str; city:str; address:Optional[str]=None; phone:Optional[str]=None; website:Optional[HttpUrl]=None
class ProductIn(BaseModel):
    title:str; brand:Optional[str]=None; model:Optional[str]=None; category:Optional[str]=None; barcode:Optional[str]=None
class OfferIn(BaseModel):
    product_id:int; store_id:int; price_toman:int=Field(gt=0); shipping_toman:int=Field(default=0,ge=0); in_stock:bool=True; product_url:HttpUrl

class FeedOfferIn(BaseModel):
    product_id:int; price_toman:int=Field(gt=0); shipping_toman:int=Field(default=0,ge=0); in_stock:bool=True; product_url:HttpUrl

class FeedBatchIn(BaseModel):
    store_id:int; offers:List[FeedOfferIn]=Field(min_length=1,max_length=1000)

@app.on_event('startup')
def startup():
    c=db(); c.close()

@app.get('/api/v1/health')
def health(): return {'status':'ok','version':'0.7.0','live_prices':'only_from_approved_seller_feeds','panels':['/seller','/admin'],'feed_import':'/api/v1/feeds/import'}

@app.get('/api/v1/provinces')
def provinces(): return {'provinces':PROVINCES}

@app.post('/api/v1/stores')
def register_store(x:StoreIn):
    if x.province not in PROVINCES: raise HTTPException(400,'استان نامعتبر است')
    c=db(); cur=c.execute('INSERT INTO stores(name,province,city,address,phone,website,status,created_at) VALUES(?,?,?,?,?,?,?,?)',(x.name,x.province,x.city,x.address,x.phone,str(x.website) if x.website else None,'pending',int(time.time())))
    c.commit(); result={'store_id':cur.lastrowid,'status':'pending_review','message':'فروشگاه پس از بررسی مدارک فعال می‌شود.'}; c.close(); return result

@app.get('/api/v1/admin/stores')
def pending_stores(x_admin_token:Optional[str]=Header(default=None)):
    if not ADMIN_TOKEN or x_admin_token != ADMIN_TOKEN: raise HTTPException(401,'admin token required')
    c=db(); rows=c.execute("SELECT id,name,province,city,address,phone,website,status,created_at FROM stores WHERE status='pending' ORDER BY created_at").fetchall(); c.close()
    return {'items':[dict(r) for r in rows]}

@app.post('/api/v1/admin/stores/{store_id}/approve')
def approve_store(store_id:int, x_admin_token:Optional[str]=Header(default=None)):
    if not ADMIN_TOKEN or x_admin_token != ADMIN_TOKEN: raise HTTPException(401,'admin token required')
    c=db(); cur=c.execute("UPDATE stores SET status='approved' WHERE id=? AND status='pending'",(store_id,)); c.commit(); changed=cur.rowcount; c.close()
    if not changed: raise HTTPException(404,'درخواست فروشگاه پیدا نشد یا قبلاً بررسی شده است')
    return {'store_id':store_id,'status':'approved'}

@app.get('/api/v1/stores/{store_id}')
def store(store_id:int):
    c=db(); r=c.execute("SELECT id,name,province,city,address,phone,website,status FROM stores WHERE id=? AND status='approved'",(store_id,)).fetchone(); c.close()
    if not r: raise HTTPException(404,'فروشگاه تأییدشده پیدا نشد')
    return dict(r)

@app.post('/api/v1/products')
def add_product(x:ProductIn, x_feed_token:Optional[str]=Header(default=None)):
    if not FEED_TOKEN or x_feed_token != FEED_TOKEN: raise HTTPException(401,'feed token required')
    c=db(); cur=c.execute('INSERT INTO products(title,brand,model,category,barcode,created_at) VALUES(?,?,?,?,?,?)',(x.title,x.brand,x.model,x.category,x.barcode,int(time.time())))
    c.commit(); out={'product_id':cur.lastrowid}; c.close(); return out

@app.get('/api/v1/products')
def search_products(query:str=Query(min_length=1), category:Optional[str]=None):
    c=db(); rows=c.execute('SELECT id,title,brand,model,category,barcode FROM products WHERE title LIKE ? AND (? IS NULL OR category=?) ORDER BY title LIMIT 50',(f'%{query}%',category,category)).fetchall(); c.close(); return {'items':[dict(r) for r in rows]}

@app.post('/api/v1/offers')
def upsert_offer(x:OfferIn, x_feed_token:Optional[str]=Header(default=None)):
    if not FEED_TOKEN or x_feed_token != FEED_TOKEN: raise HTTPException(401,'feed token required')
    c=db();
    p=c.execute('SELECT id FROM products WHERE id=?',(x.product_id,)).fetchone(); s=c.execute("SELECT id FROM stores WHERE id=? AND status='approved'",(x.store_id,)).fetchone()
    if not p or not s: c.close(); raise HTTPException(400,'product or approved store not found')
    c.execute('INSERT INTO offers(product_id,store_id,price_toman,shipping_toman,in_stock,product_url,updated_at) VALUES(?,?,?,?,?,?,?)',(x.product_id,x.store_id,x.price_toman,x.shipping_toman,int(x.in_stock),str(x.product_url),int(time.time())))
    c.commit(); c.close(); return {'status':'accepted','note':'Offer is seller-submitted; verify freshness and stock before purchase.'}

@app.post('/api/v1/feeds/import')
def import_feed(batch:FeedBatchIn, x_feed_token:Optional[str]=Header(default=None)):
    """Bulk import offers from an approved seller's authorized JSON feed."""
    if not FEED_TOKEN or x_feed_token != FEED_TOKEN:
        raise HTTPException(401,'feed token required')
    c=db()
    store=c.execute("SELECT id FROM stores WHERE id=? AND status='approved'",(batch.store_id,)).fetchone()
    if not store:
        c.close(); raise HTTPException(403,'فروشگاه باید ابتدا تأیید شود')
    accepted=0; rejected=[]; now=int(time.time())
    for i,item in enumerate(batch.offers):
        exists=c.execute('SELECT id FROM products WHERE id=?',(item.product_id,)).fetchone()
        if not exists:
            rejected.append({'index':i,'reason':'محصول پیدا نشد'}); continue
        c.execute('INSERT INTO offers(product_id,store_id,price_toman,shipping_toman,in_stock,product_url,updated_at) VALUES(?,?,?,?,?,?,?)',
          (item.product_id,batch.store_id,item.price_toman,item.shipping_toman,int(item.in_stock),str(item.product_url),now))
        accepted+=1
    c.commit(); c.close()
    return {'store_id':batch.store_id,'accepted':accepted,'rejected':rejected,'updated_at':now}

@app.get('/api/v1/feeds/template')
def feed_template():
    return {'store_id':123,'offers':[{'product_id':456,'price_toman':1250000,'shipping_toman':50000,'in_stock':True,'product_url':'https://shop.example/product/456'}], 'note':'نمونه است؛ شناسه‌ها و نشانی را با داده واقعی فروشگاه جایگزین کنید.'}


@app.get('/api/v1/feeds/template.csv')
def feed_csv_template():
    """Download a UTF-8 CSV template for an authorized seller feed."""
    content = 'product_id,price_toman,shipping_toman,in_stock,product_url\n456,1250000,50000,true,https://shop.example/product/456\n'
    return Response(content=content, media_type='text/csv; charset=utf-8', headers={'Content-Disposition':'attachment; filename=arzouni-price-feed-template.csv'})

@app.post('/api/v1/feeds/import.csv')
async def import_csv_feed(request: Request, store_id: int = Query(gt=0), x_feed_token: Optional[str] = Header(default=None)):
    """Import a seller-authorized UTF-8 CSV. Required columns: product_id,price_toman,shipping_toman,in_stock,product_url."""
    if not FEED_TOKEN or x_feed_token != FEED_TOKEN:
        raise HTTPException(401, 'feed token required')
    raw = await request.body()
    if len(raw) > 2_000_000:
        raise HTTPException(413, 'فایل حداکثر باید ۲ مگابایت باشد')
    try:
        text = raw.decode('utf-8-sig')
        reader = csv.DictReader(io.StringIO(text))
        required = {'product_id','price_toman','shipping_toman','in_stock','product_url'}
        if not reader.fieldnames or not required.issubset(set(reader.fieldnames)):
            raise ValueError('ستون‌های الزامی CSV کامل نیستند')
        rows = list(reader)
    except (UnicodeDecodeError, csv.Error, ValueError) as exc:
        raise HTTPException(400, f'فایل CSV معتبر نیست: {exc}')
    if not rows or len(rows) > 1000:
        raise HTTPException(400, 'فایل باید بین ۱ تا ۱۰۰۰ ردیف داشته باشد')
    c=db()
    store=c.execute("SELECT id FROM stores WHERE id=? AND status='approved'",(store_id,)).fetchone()
    if not store:
        c.close(); raise HTTPException(403, 'فروشگاه باید ابتدا تأیید شود')
    accepted=0; rejected=[]; now=int(time.time())
    for i,row in enumerate(rows, start=2):
        try:
            product_id=int(row['product_id']); price=int(row['price_toman']); shipping=int(row['shipping_toman'] or 0)
            stock=str(row['in_stock']).strip().lower() in ('1','true','yes','بله')
            url=str(row['product_url']).strip()
            if product_id <= 0 or price <= 0 or shipping < 0 or not url.startswith(('https://','http://')):
                raise ValueError('مقادیر شناسه، قیمت، ارسال یا نشانی نامعتبر است')
            if not c.execute('SELECT id FROM products WHERE id=?',(product_id,)).fetchone():
                raise ValueError('محصول پیدا نشد')
            c.execute('INSERT INTO offers(product_id,store_id,price_toman,shipping_toman,in_stock,product_url,updated_at) VALUES(?,?,?,?,?,?,?)',(product_id,store_id,price,shipping,int(stock),url,now))
            accepted += 1
        except (ValueError, TypeError, KeyError) as exc:
            rejected.append({'row':i,'reason':str(exc)})
    c.commit(); c.close()
    return {'store_id':store_id,'accepted':accepted,'rejected':rejected,'updated_at':now,'note':'قیمت‌ها فقط از فایل مجاز فروشنده دریافت شده‌اند؛ پیش از خرید قیمت و موجودی را بررسی کنید.'}

@app.get('/api/v1/products/{product_id}/offers')
def offers(product_id:int, province:Optional[str]=None, city:Optional[str]=None):
    c=db(); rows=c.execute('''SELECT o.id,o.price_toman,o.shipping_toman,(o.price_toman+o.shipping_toman) total_toman,o.in_stock,o.product_url,o.updated_at,s.id store_id,s.name store_name,s.province,s.city,s.address,s.phone FROM offers o JOIN stores s ON s.id=o.store_id WHERE o.product_id=? AND s.status='approved' AND (? IS NULL OR s.province=?) AND (? IS NULL OR s.city=?) ORDER BY total_toman ASC''',(product_id,province,province,city,city)).fetchall(); c.close()
    return {'product_id':product_id,'offers':[dict(r) for r in rows],'comparison_rule':'price_toman + shipping_toman; in-stock offers should be preferred','freshness_note':'updated_at is Unix time; verify stock and final price with seller before purchase.'}
