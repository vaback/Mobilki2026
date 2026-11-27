package com.example.productcard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.productcard.ui.theme.ProductCardTheme
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProductCardTheme {
                ProductCard()
            }
        }
    }
}

@Composable
fun ProductCard() {
    var quantity by remember { mutableIntStateOf(1) }
    var purchaseMessage by remember { mutableStateOf("") }
    val unitPrice = 2_500
    val totalPrice = unitPrice * quantity
    val priceFormat = remember {
        NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU"))
    }
    val formattedTotal = priceFormat.format(totalPrice)
    Card(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Image(
                painter = painterResource(id = R.drawable.backpack),
                contentDescription = "Рюкзак",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            Text(
                text = "Рюкзак",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Удобный городской рюкзак",
                fontSize = 14.sp,
                color = Color(0xFF475569)
            )
            Text(
                text = "Цена за штуку: $unitPrice ₽",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            val quantityButtonColors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEAF2FD),
                contentColor = Color(0xFF111B39),
                disabledContainerColor = Color(0xFFEAF2FD),
                disabledContentColor = Color(0xFF66758C)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { quantity-- },
                    enabled = quantity > 1,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = quantityButtonColors
                ) {
                    Text("−", fontSize = 20.sp)
                }

                Text(
                    text = "$quantity",
                    modifier = Modifier.width(72.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp
                )

                Button(
                    onClick = { quantity++ },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = quantityButtonColors
                ) {
                    Text("+", fontSize = 20.sp)
                }
            }
            Text("Итого: $totalPrice ₽")
            Button(
                onClick = {
                    purchaseMessage = "$quantity шт. на сумму $formattedTotal ₽"
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF207DFA),
                    contentColor = Color.White
                )
            ) {
                Text("Купить")
            }

            if (purchaseMessage.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .background(Color(0xFFE5F7FC), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(Color(0xFF08A654), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Column {
                        Text("Товар добавлен!", fontWeight = FontWeight.Bold)
                        Text(purchaseMessage, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}