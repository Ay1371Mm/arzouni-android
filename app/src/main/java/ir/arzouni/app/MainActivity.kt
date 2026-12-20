package ir.arzouni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Green = Color(0xFF087F5B)
private val Background = Color(0xFFF5F7F6)
private val Dark = Color(0xFF202824)

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: String,
    val shop: String,
    val emoji: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArzouniApp() }
    }
}

@Composable
fun ArzouniApp() {
    val products = listOf(
        Product(1, "گوشی سامسونگ", "دیجیتال", "۱۸٬۹۰۰٬۰۰۰", "فروشگاه نمونه الف", "📱"),
        Product(2, "هدفون بی‌سیم", "دیجیتال", "۱٬۲۵۰٬۰۰۰", "فروشگاه نمونه ب", "🎧"),
        Product(3, "کتانی روزمره", "پوشاک", "۲٬۴۸۰٬۰۰۰", "فروشگاه نمونه پ", "👟"),
        Product(4, "قهوه یک کیلویی", "خانه", "۶۸۰٬۰۰۰", "فروشگاه نمونه ت", "☕"),
        Product(5, "ساعت هوشمند", "دیجیتال", "۲٬۱۰۰٬۰۰۰", "فروشگاه نمونه ث", "⌚"),
        Product(6, "کوله پشتی", "پوشاک", "۹۸۰٬۰۰۰", "فروشگاه نمونه ج", "🎒")
    )

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var city by remember { mutableStateOf("تهران") }
    var showCities by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(setOf<Int>()) }

    val categories = listOf("همه", "دیجیتال", "پوشاک", "خانه")
    val filteredProducts = products.filter { product ->
        val matchesQuery = product.name.contains(query.trim(), ignoreCase = true)
        val matchesCategory = selectedCategory == "همه" || product.category == selectedCategory
        val matchesTab = selectedTab != 1 || favorites.contains(product.id)
        matchesQuery && matchesCategory && matchesTab
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Green,
                background = Background,
                surface = Color.White
            )
        ) {
            Scaffold(
                containerColor = Background,
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("خانه") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.Favorite, null) },
                            label = { Text("علاقه‌مندی‌ها") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                selectedCategory = "همه"
                            },
                            icon = { Icon(Icons.Default.Apps, null) },
                            label = { Text("دسته‌بندی") }
                        )
                    }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ارزونی", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Green)
                                Text("هوشمندانه بخر، کمتر پول بده!", fontSize = 12.sp, color = Color.Gray)
                            }
                            Row(
                                modifier = Modifier
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .clickable { showCities = true }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, null, tint = Green)
                                Spacer(Modifier.width(5.dp))
                                Text(city, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.KeyboardArrowDown, null)
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("دنبال چه کالایی می‌گردی؟") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Green) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Default.Close, null)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Green)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("ارزان‌تر بخر!", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Text("قیمت‌ها را مقایسه کن و خرید بهتری داشته باش.", color = Color.White, fontSize = 13.sp)
                                }
                                Text("🛍️", fontSize = 42.sp)
                            }
                        }
                    }

                    item {
                        Column {
                            Text("دسته‌بندی کالاها", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = { selectedCategory = category },
                                        label = { Text(category) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (selectedTab == 1) "علاقه‌مندی‌های من" else "کالاهای پیشنهادی",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Dark
                            )
                            Text("${filteredProducts.size} کالا", color = Color.Gray, fontSize = 12.sp)
                        }
                    }

                    if (filteredProducts.isEmpty()) {
                        item {
                            Text(
                                if (selectedTab == 1) "هنوز کالایی به علاقه‌مندی‌ها اضافه نکرده‌ای." else "کالایی پیدا نشد.",
                                modifier = Modifier.fillMaxWidth().padding(30.dp),
                                textAlign = TextAlign.Center,
                                color = Color.Gray
                            )
                        }
                    }

                    items(filteredProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = favorites.contains(product.id),
                            onFavoriteClick = {
                                favorites = if (favorites.contains(product.id)) favorites - product.id
                                else favorites + product.id
                            }
                        )
                    }

                    item {
                        Text(
                            "ارزونی | نسخه آزمایشی — قیمت‌ها نمونه هستند",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (showCities) {
                AlertDialog(
                    onDismissRequest = { showCities = false },
                    title = { Text("انتخاب شهر") },
                    text = {
                        Column {
                            listOf("تهران", "مشهد", "اصفهان", "شیراز", "تبریز", "کرج", "اهواز").forEach { item ->
                                TextButton(
                                    onClick = {
                                        city = item
                                        showCities = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(item, color = Dark)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCities = false }) { Text("بستن") }
                    }
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(75.dp).background(Color(0xFFF0F5F2), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(product.emoji, fontSize = 36.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Dark)
                Spacer(Modifier.height(5.dp))
                Text(product.category, color = Color.Gray, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Text("${product.price} تومان", color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("فروشنده: ${product.shop}", color = Color.Gray, fontSize = 10.sp)
                Text("قیمت آزمایشی", color = Color(0xFFB36B00), fontSize = 10.sp)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (isFavorite) Color.Red else Color.Gray
                )
            }
        }
    }
}
