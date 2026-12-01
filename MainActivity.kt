package ir.arzouni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

data class Product(val name: String, val category: String, val price: String, val shop: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArzouniApp() }
    }
}

@Composable
fun ArzouniApp() {
    val products = listOf(
        Product("گوشی هوشمند سامسونگ", "موبایل و دیجیتال", "۱۸٬۹۰۰٬۰۰۰ تومان", "فروشگاه نمونه الف"),
        Product("هدفون بی‌سیم", "لوازم جانبی", "۱٬۲۵۰٬۰۰۰ تومان", "فروشگاه نمونه ب"),
        Product("کتانی روزمره", "پوشاک", "۲٬۴۸۰٬۰۰۰ تومان", "فروشگاه نمونه پ"),
        Product("قهوه یک کیلویی", "خانه و آشپزخانه", "۶۸۰٬۰۰۰ تومان", "فروشگاه نمونه ت")
    )
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("همه") }
    val categories = listOf("همه", "دیجیتال", "پوشاک", "خانه")

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF087F5B),
                secondary = androidx.compose.ui.graphics.Color(0xFFFFB703),
                background = androidx.compose.ui.graphics.Color(0xFFF7F8FA)
            )
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("خانه") })
                        NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.FavoriteBorder, null) }, label = { Text("علاقه‌مندی‌ها") })
                    }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text("ارزونی", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("هوشمندانه بخر، کمتر پول بده!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            placeholder = { Text("نام کالا را جست‌وجو کن...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) }
                        )
                    }
                    item {
                        Text("دسته‌بندی‌ها", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            categories.forEach { category ->
                                FilterChip(
                                    selected = selected == category,
                                    onClick = { selected = category },
                                    label = { Text(category) }
                                )
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("مقایسه قیمت در یک نگاه", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("قیمت‌ها و فروشندگان را کنار هم بررسی کن.", color = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                    }
                    item { Text("کالاهای پیشنهادی", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                    val filtered = products.filter {
                        (query.isBlank() || it.name.contains(query)) &&
                        (selected == "همه" || it.category.contains(selected) ||
                            (selected == "دیجیتال" && it.category.contains("دیجیتال")) ||
                            (selected == "خانه" && it.category.contains("خانه")))
                    }
                    items(filtered) { product ->
                        Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(product.category, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                Text(product.price, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("فروشنده: ${product.shop}", fontSize = 13.sp)
                                Text("اطلاعات نمایشی؛ قیمت واقعی هنوز متصل نشده است.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                            }
                        }
                    }
                    if (filtered.isEmpty()) item {
                        Text("کالایی پیدا نشد.", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                    item {
                        Text("نسخه اولیه نمایشی ارزونی", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
