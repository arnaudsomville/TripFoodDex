package com.tripfooddex.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Navy = Color(0xFF0B121B)
private val Panel = Color(0xFF1D2A3B)
private val PanelHigh = Color(0xFF28384D)
private val TopBar = Color(0xFF162131)
private val Yellow = Color(0xFFFFD84D)
private val Mint = Color(0xFF6AF0C4)
private val Muted = Color(0xFFC2CEDD)
private val Outline = Color(0xFF52657C)

 data class Food(val id:String,val name:String,val country:String,val flag:String,val category:String,val emoji:String,val desc:String,val maxPrice:Double,val currency:String="€",val sf:Boolean=false,val artwork:Int?=null)
internal val foods = listOf(
 Food("pt64","Aguardente de Medronho","Portugal","🇵🇹","Drink","🥃","Traditional strawberry-tree spirit from Portugal's south and interior.",4.0,"€",true,R.drawable.food_pt64),
 Food("pt50","Alheira","Portugal","🇵🇹","Charcuterie","🌭","Smoked sausage traditionally made with bread and poultry or other meats.",12.0,"€",true,R.drawable.food_pt50),
 Food("pt07","Amêijoas à Bulhão Pato","Portugal","🇵🇹","Petiscos","🦪","Clams steamed with garlic, coriander, olive oil and white wine.",17.0,"€",true,R.drawable.food_pt07),
 Food("pt16","Arroz de Marisco","Portugal","🇵🇹","Main dish","🦐","Portuguese seafood rice, rich and brothy, often served for sharing.",23.0,"€",false,R.drawable.food_pt16),
 Food("pt33","Arroz de Polvo","Portugal","🇵🇹","Main dish","🐙","Tender octopus simmered with rice, tomato and herbs.",18.0,"€",false,R.drawable.food_pt33),
 Food("pt23","Arroz Doce","Portugal","🇵🇹","Dessert","🍚","Portuguese rice pudding flavoured with lemon and cinnamon.",3.5,"€",true,R.drawable.food_pt23),
 Food("pt43","Azeitonas Temperadas","Portugal","🇵🇹","Petiscos","🫒","Olives seasoned with garlic, herbs and olive oil.",2.0,"€",true,R.drawable.food_pt43),
 Food("pt34","Açorda de Marisco","Portugal","🇵🇹","Main dish","🍤","Bread-based seafood dish with garlic, coriander and a soft texture.",20.0,"€",false,R.drawable.food_pt34),
 Food("pt03","Bacalhau à Brás","Portugal","🇵🇹","Main dish","🐟","Shredded cod with matchstick potatoes, egg and olives.",16.0,"€",false,R.drawable.food_pt03),
 Food("pt28","Bica","Portugal","🇵🇹","Drink","☕","Lisbon-style short espresso, usually drunk standing at the counter.",1.2,"€",true,R.drawable.food_pt28),
 Food("pt02","Bifana","Portugal","🇵🇹","Street food","🥪","Pork sandwich marinated with garlic, white wine and spices.",5.0,"€",true,R.drawable.food_pt02),
 Food("pt24","Bola de Berlim","Portugal","🇵🇹","Dessert","🍩","Sugar-dusted doughnut, commonly filled with egg-yolk custard.",2.5,"€",true,R.drawable.food_pt24),
 Food("pt20","Bolo-Rei","Portugal","🇵🇹","Dessert","👑","Festive crown-shaped fruit cake with candied fruit and nuts.",3.0,"€",true,R.drawable.food_pt20),
 Food("pt60","Broas Castelares","Portugal","🇵🇹","Dessert","🍠","Soft sweet-potato and coconut cakes, especially popular around Christmas.",2.0,"€",true,R.drawable.food_pt60),
 Food("pt17","Caldo Verde","Portugal","🇵🇹","Snack","🥣","Kale and potato soup with a slice of chouriço.",4.0,"€",true,R.drawable.food_pt17),
 Food("pt46","Caracóis à Portuguesa","Portugal","🇵🇹","Petiscos","🐌","Small snails simmered with garlic, oregano and broth, seasonal.",8.0,"€",true,R.drawable.food_pt46),
 Food("pt19","Carne de Porco à Alentejana","Portugal","🇵🇹","Main dish","🍖","Pork and clams cooked with garlic, wine, coriander and potatoes.",18.0,"€",false,R.drawable.food_pt19),
 Food("pt32","Cataplana de Marisco","Portugal","🇵🇹","Main dish","🦐","Algarve seafood stew steamed in a clam-shaped copper pan.",25.0,"€",false,R.drawable.food_pt32),
 Food("pt11","Chouriço Assado","Portugal","🇵🇹","Petiscos","🌭","Flame-grilled Portuguese smoked sausage, often shared as a starter.",8.0,"€",true,R.drawable.food_pt11),
 Food("pt14","Conservas Portuguesas","Portugal","🇵🇹","Petiscos","🐟","Tinned sardines, mackerel or tuna; look for quality local producers.",7.0,"€",true,R.drawable.food_pt14),
 Food("pt18","Cozido à Portuguesa","Portugal","🇵🇹","Main dish","🍲","Hearty boiled-meat and vegetable platter with several sausages.",18.0,"€",false,R.drawable.food_pt18),
 Food("pt08","Croquete de Carne","Portugal","🇵🇹","Street food","🥟","Portuguese beef croquette, usually served hot at a counter.",2.5,"€",true,R.drawable.food_pt08),
 Food("pt38","Empada de Galinha","Portugal","🇵🇹","Street food","🥧","Small savoury pastry filled with seasoned chicken.",2.5,"€",true,R.drawable.food_pt38),
 Food("pt52","Farinheira","Portugal","🇵🇹","Charcuterie","🌭","Soft smoked sausage made with wheat flour, pork fat and seasoning.",8.0,"€",true,R.drawable.food_pt52),
 Food("pt35","Feijoada à Transmontana","Portugal","🇵🇹","Main dish","🥘","Bean stew with pork and smoked sausages from Trás-os-Montes.",16.0,"€",false,R.drawable.food_pt35),
 Food("pt68","Fino","Portugal","🇵🇹","Drink","🍺","Small draught beer, the common term in Porto and northern Portugal.",2.5,"€",true,R.drawable.food_pt68),
 Food("pt31","Francesinha","Portugal","🇵🇹","Main dish","🥪","Porto sandwich layered with meats, cheese and a hot beer-tomato sauce.",15.0,"€",false,R.drawable.food_pt31),
 Food("pt65","Galão","Portugal","🇵🇹","Drink","🥛","Portuguese milky coffee served in a tall glass.",2.0,"€",true,R.drawable.food_pt65),
 Food("pt47","Gambas à Guilho","Portugal","🇵🇹","Petiscos","🦐","Prawns sizzling in garlic, olive oil and sometimes chilli.",14.0,"€",true,R.drawable.food_pt47),
 Food("pt04","Ginjinha","Portugal","🇵🇹","Drink","🍒","Sour-cherry liqueur, often served in a tiny cup.",2.5,"€",true,R.drawable.food_pt04),
 Food("pt27","Imperial","Portugal","🇵🇹","Drink","🍺","Small draught beer, the everyday Lisbon term for a beer on tap.",2.5,"€",true,R.drawable.food_pt27),
 Food("pt59","Jesuítas","Portugal","🇵🇹","Dessert","🥐","Triangular puff pastry with sweet egg cream and crisp icing.",2.5,"€",true,R.drawable.food_pt59),
 Food("pt61","Licor Beirão","Portugal","🇵🇹","Drink","🥃","Herbal liqueur from Lousã, traditionally served over ice or in cocktails.",3.0,"€",true,R.drawable.food_pt61),
 Food("pt67","Mazagran","Portugal","🇵🇹","Drink","🧊","Portuguese iced coffee drink, often with lemon and sugar.",2.5,"€",true,R.drawable.food_pt67),
 Food("pt66","Meia de Leite","Portugal","🇵🇹","Drink","☕","Espresso mixed with hot milk, usually served in a cup.",1.8,"€",true,R.drawable.food_pt66),
 Food("pt44","Moelas","Portugal","🇵🇹","Petiscos","🍲","Chicken gizzards slowly simmered in a spicy tomato and wine sauce.",7.0,"€",true,R.drawable.food_pt44),
 Food("pt51","Morcela Assada","Portugal","🇵🇹","Charcuterie","🌭","Portuguese blood sausage, grilled or pan-fried and served in slices.",8.0,"€",true,R.drawable.food_pt51),
 Food("pt63","Moscatel de Setúbal","Portugal","🇵🇹","Drink","🍷","Aromatic fortified muscat wine from the Setúbal peninsula.",4.0,"€",true,R.drawable.food_pt63),
 Food("pt55","Ovos Moles de Aveiro","Portugal","🇵🇹","Dessert","🥚","Egg-yolk and sugar filling wrapped in delicate wafer shapes.",3.0,"€",true,R.drawable.food_pt55),
 Food("pt41","Ovos Verdes","Portugal","🇵🇹","Petiscos","🥚","Hard-boiled eggs with seasoned yolk, coated and fried.",2.0,"€",true,R.drawable.food_pt41),
 Food("pt01","Pastel de Nata","Portugal","🇵🇹","Dessert","🥧","Custard tart with crisp, flaky pastry and cinnamon.",1.5,"€",false,R.drawable.food_pt01),
 Food("pt58","Pastel de Tentúgal","Portugal","🇵🇹","Dessert","🥐","Very thin, crisp pastry wrapped around sweet egg-yolk filling.",3.0,"€",true,R.drawable.food_pt58),
 Food("pt05","Pastéis de Bacalhau","Portugal","🇵🇹","Snack","🐟","Codfish and potato fritters, crisp outside and soft inside.",2.5,"€",true,R.drawable.food_pt05),
 Food("pt36","Pataniscas de Bacalhau","Portugal","🇵🇹","Snack","🐟","Fluffy battered cod fritters, often served with rice or as a petisco.",8.0,"€",true,R.drawable.food_pt36),
 Food("pt10","Peixinhos da Horta","Portugal","🇵🇹","Snack","🫛","Green beans dipped in batter and fried until crisp.",6.0,"€",true,R.drawable.food_pt10),
 Food("pt48","Percebes","Portugal","🇵🇹","Petiscos","🦪","Goose barnacles, simply boiled and served chilled; often expensive.",22.0,"€",true,R.drawable.food_pt48),
 Food("pt45","Pica-Pau","Portugal","🇵🇹","Petiscos","🥩","Bite-sized beef pieces in a garlic, mustard and beer sauce, for sharing.",10.0,"€",true,R.drawable.food_pt45),
 Food("pt06","Polvo à Lagareiro","Portugal","🇵🇹","Main dish","🐙","Roasted octopus with crushed potatoes, garlic and generous olive oil.",25.0,"€",false,R.drawable.food_pt06),
 Food("pt09","Prego no Pão","Portugal","🇵🇹","Street food","🥩","Thin beef steak in a crusty roll, often with mustard.",6.0,"€",true,R.drawable.food_pt09),
 Food("pt12","Presunto","Portugal","🇵🇹","Charcuterie","🍖","Air-dried Portuguese ham, sliced thinly and served as a petisco.",8.0,"€",true,R.drawable.food_pt12),
 Food("pt39","Pão com Chouriço","Portugal","🇵🇹","Street food","🥖","Freshly baked bread with smoky chouriço sausage inside.",3.5,"€",true,R.drawable.food_pt39),
 Food("pt22","Pão de Deus","Portugal","🇵🇹","Dessert","🥥","Soft sweet bun topped with a coconut crust.",2.0,"€",true,R.drawable.food_pt22),
 Food("pt56","Pão de Ló","Portugal","🇵🇹","Dessert","🍰","Light Portuguese sponge cake, sometimes with a creamy centre.",4.0,"€",true,R.drawable.food_pt56),
 Food("pt25","Queijadas","Portugal","🇵🇹","Dessert","🧁","Small sweet cheese or fresh-cheese pastries, with regional versions.",2.0,"€",true,R.drawable.food_pt25),
 Food("pt13","Queijo da Serra","Portugal","🇵🇹","Cheese","🧀","Rich, buttery sheep's-milk cheese from Serra da Estrela.",7.0,"€",true,R.drawable.food_pt13),
 Food("pt53","Queijo de Azeitão","Portugal","🇵🇹","Cheese","🧀","Soft sheep's-milk cheese from the Setúbal area, often spoonable when ripe.",7.0,"€",true,R.drawable.food_pt53),
 Food("pt54","Queijo São Jorge","Portugal","🇵🇹","Cheese","🧀","Firm, tangy aged cow's-milk cheese from the Azores.",7.0,"€",true,R.drawable.food_pt54),
 Food("pt37","Rissol de Camarão","Portugal","🇵🇹","Street food","🥟","Half-moon pastry filled with creamy prawn mixture and fried.",2.0,"€",true,R.drawable.food_pt37),
 Food("pt69","Salada de Orelha","Portugal","🇵🇹","Petiscos","🥗","Marinated pig-ear salad with garlic, parsley and vinegar.",7.0,"€",true,R.drawable.food_pt69),
 Food("pt49","Salada de Polvo","Portugal","🇵🇹","Petiscos","🐙","Octopus salad with onion, parsley, olive oil and vinegar.",9.0,"€",true,R.drawable.food_pt49),
 Food("pt40","Sandes de Leitão","Portugal","🇵🇹","Street food","🥪","Crusty roll filled with succulent roast suckling pig.",7.0,"€",true,R.drawable.food_pt40),
 Food("pt15","Sardinhas Assadas","Portugal","🇵🇹","Main dish","🐟","Charcoal-grilled sardines, especially associated with summer festivals.",15.0,"€",false,R.drawable.food_pt15),
 Food("pt29","Sumol","Portugal","🇵🇹","Drink","🥤","Portuguese fizzy fruit soft drink, especially orange or pineapple.",2.0,"€",true,R.drawable.food_pt29),
 Food("pt57","Toucinho do Céu","Portugal","🇵🇹","Dessert","🍰","Dense almond and egg-yolk cake with a rich convent-pastry heritage.",3.0,"€",true,R.drawable.food_pt57),
 Food("pt21","Travesseiros de Sintra","Portugal","🇵🇹","Dessert","🥐","Flaky pillow-shaped pastry filled with almond and egg cream.",3.0,"€",true,R.drawable.food_pt21),
 Food("pt42","Tremoços","Portugal","🇵🇹","Petiscos","🫛","Brined lupin beans served in a bowl alongside a drink.",2.0,"€",true,R.drawable.food_pt42),
 Food("pt62","Vinho da Madeira","Portugal","🇵🇹","Drink","🍷","Fortified Madeira wine, from dry Sercial to rich Malvasia styles.",5.0,"€",true,R.drawable.food_pt62),
 Food("pt30","Vinho do Porto","Portugal","🇵🇹","Drink","🍷","Fortified Douro wine; try ruby, tawny or white styles.",4.0,"€",true,R.drawable.food_pt30),
 Food("pt26","Vinho Verde","Portugal","🇵🇹","Drink","🍷","Fresh, often lightly sparkling wine from Portugal's Minho region.",4.0,"€",true,R.drawable.food_pt26),
 Food("fi028","Aura cheese","Finland","🇫🇮","Cheese","🧀","Finnish blue cheese with a creamy, salty character.",6.0,"€",false,R.drawable.food_fi028),
 Food("fi038","Cloudberry liqueur","Finland","🇫🇮","Drink","🥃","Northern berry liqueur with fragrant cloudberry character.",7.0,"€",false,R.drawable.food_fi038),
 Food("fi039","Finnish coffee","Finland","🇫🇮","Drink","☕","Light-roast filter coffee, often enjoyed throughout the day.",3.0,"€",true,R.drawable.food_fi039),
 Food("fi036","Glögi","Finland","🇫🇮","Drink","🍷","Spiced mulled drink served hot, with alcoholic and non-alcoholic versions.",5.0,"€",true,R.drawable.food_fi036),
 Food("fi026","Graavilohi","Finland","🇫🇮","Snack","🐟","Cured salmon with dill, often served with rye bread.",12.0,"€",true,R.drawable.food_fi026),
 Food("fi010","Grillimakkara","Finland","🇫🇮","Street food","🌭","Finnish grilled sausage, often eaten with mustard.",4.0,"€",true,R.drawable.food_fi010),
 Food("fi019","Hernekeitto","Finland","🇫🇮","Main dish","🥣","Thick Finnish pea soup, traditionally served on Thursdays.",10.0,"€",false,R.drawable.food_fi019),
 Food("fi021","Kalakeitto","Finland","🇫🇮","Main dish","🍲","Finnish fish soup with potatoes, cream and dill.",16.0,"€",false,R.drawable.food_fi021),
 Food("fi014","Kalakukko","Finland","🇫🇮","Main dish","🥧","Savo rye-crust loaf baked around fish and pork or bacon.",16.0,"€",false,R.drawable.food_fi014),
 Food("fi018","Karjalanpaisti","Finland","🇫🇮","Main dish","🍲","Karelian meat stew slowly baked with pork and beef.",18.0,"€",false,R.drawable.food_fi018),
 Food("fi01","Karjalanpiirakka","Finland","🇫🇮","Snack","🥟","Thin rye-crust Karelian pastry filled with rice porridge, often topped with egg butter.",3.0,"€",true,R.drawable.food_fi01),
 Food("fi013","Karjalanpiirakka with egg butter","Finland","🇫🇮","Snack","🥟","Karelian rice pasty topped with butter mixed with chopped egg.",3.0,"€",true,R.drawable.food_fi013),
 Food("fi02","Korvapuusti","Finland","🇫🇮","Dessert","🍥","Finnish cinnamon-cardamom bun, generously scented and baked until golden.",4.0,"€",true,R.drawable.food_fi02),
 Food("fi037","Kotikalja","Finland","🇫🇮","Drink","🍺","Low-alcohol or non-alcoholic home-style malt beverage.",4.0,"€",true,R.drawable.food_fi037),
 Food("fi031","Laskiaispulla","Finland","🇫🇮","Dessert","🥯","Cardamom bun filled with almond paste or jam and whipped cream.",5.0,"€",true,R.drawable.food_fi031),
 Food("fi05","Leipäjuusto","Finland","🇫🇮","Cheese","🧀","Squeaky Finnish baked cheese, traditionally served warm with cloudberry jam.",7.0,"€",false,R.drawable.food_fi05),
 Food("fi07","Lihapiirakka","Finland","🇫🇮","Street food","🥟","Deep-fried savoury dough pocket filled with minced meat and rice.",5.0,"€",true,R.drawable.food_fi07),
 Food("fi009","Lihapiirakka with makkara","Finland","🇫🇮","Street food","🥟","Fried meat-and-rice pastry sometimes filled with sausage and condiments.",6.0,"€",true,R.drawable.food_fi009),
 Food("fi022","Lihapullat","Finland","🇫🇮","Main dish","🍖","Finnish meatballs served with gravy, potatoes and lingonberries.",16.0,"€",false,R.drawable.food_fi022),
 Food("fi03","Lohikeitto","Finland","🇫🇮","Main dish","🍲","Creamy salmon soup with potatoes, leeks and dill.",15.0,"€",false,R.drawable.food_fi03),
 Food("fi035","Long drink / Lonkero","Finland","🇫🇮","Drink","🍹","Finnish gin-and-grapefruit long drink, widely sold canned or on tap.",7.0,"€",true,R.drawable.food_fi035),
 Food("fi017","Lörtsy","Finland","🇫🇮","Street food","🥟","Savonlinna thin pastry, savoury meat-filled or sweet apple-filled.",5.0,"€",true,R.drawable.food_fi017),
 Food("fi023","Maksalaatikko","Finland","🇫🇮","Main dish","🥘","Baked liver casserole with rice and raisins, traditionally served with lingonberry.",12.0,"€",false,R.drawable.food_fi023),
 Food("fi015","Mustamakkara","Finland","🇫🇮","Street food","🌭","Tampere blood sausage traditionally served with lingonberry jam.",8.0,"€",true,R.drawable.food_fi015),
 Food("fi030","Mustikkapiirakka","Finland","🇫🇮","Dessert","🫐","Blueberry pie, often made with a soft sour-cream topping.",6.0,"€",true,R.drawable.food_fi030),
 Food("fi032","Mämmi","Finland","🇫🇮","Dessert","🍮","Traditional dark rye malt pudding served with cream and sugar.",5.0,"€",false,R.drawable.food_fi032),
 Food("fi029","Oltermanni","Finland","🇫🇮","Cheese","🧀","Mild Finnish semi-hard cow-milk cheese.",5.0,"€",false,R.drawable.food_fi029),
 Food("fi020","Paistetut muikut","Finland","🇫🇮","Main dish","🐟","Pan-fried vendace, often served with mashed potato.",18.0,"€",false,R.drawable.food_fi020),
 Food("fi011","Porilainen","Finland","🇫🇮","Street food","🥪","Pori-style sausage sandwich with onion and condiments.",7.0,"€",true,R.drawable.food_fi011),
 Food("fi04","Poronkäristys","Finland","🇫🇮","Main dish","🦌","Sautéed reindeer served with mashed potatoes and lingonberries.",25.0,"€",false,R.drawable.food_fi04),
 Food("fi027","Poronkäristys jerky","Finland","🇫🇮","Charcuterie","🥩","Dried or smoked reindeer meat, sold as a northern snack.",8.0,"€",true,R.drawable.food_fi027),
 Food("fi033","Pulla","Finland","🇫🇮","Dessert","🍞","Cardamom-scented Finnish sweet bread.",4.0,"€",true,R.drawable.food_fi033),
 Food("fi024","Rosolli","Finland","🇫🇮","Snack","🥗","Beetroot, potato and vegetable salad, especially at Christmas.",8.0,"€",false,R.drawable.food_fi024),
 Food("fi012","Ruisleipä","Finland","🇫🇮","Snack","🍞","Dense sour rye bread, a Finnish everyday staple.",4.0,"€",true,R.drawable.food_fi012),
 Food("fi08","Runebergintorttu","Finland","🇫🇮","Dessert","🧁","Almond and rum-scented cake topped with raspberry jam and icing.",4.0,"€",false,R.drawable.food_fi08),
 Food("fi016","Rönttönen","Finland","🇫🇮","Snack","🥧","Kainuu rye pastry filled with sweetened mashed potato and lingonberry.",4.0,"€",true,R.drawable.food_fi016),
 Food("fi06","Salmiakki","Finland","🇫🇮","Snack","🍬","Salty liquorice flavoured with ammonium chloride, a Finnish classic.",3.0,"€",true,R.drawable.food_fi06),
 Food("fi034","Salmiakkikossu","Finland","🇫🇮","Drink","🥃","Salty-liquorice flavoured liqueur based on vodka.",6.0,"€",false,R.drawable.food_fi034),
 Food("fi025","Silli ja uudet perunat","Finland","🇫🇮","Snack","🐟","Pickled herring served with new potatoes and dill.",12.0,"€",true,R.drawable.food_fi025),
 Food("fr019","Boeuf bourguignon","France","🇫🇷","Main dish","🍲","Beef braised slowly in Burgundy wine with vegetables.",24.0,"€",false,R.drawable.food_fr019),
 Food("fr022","Bouillabaisse","France","🇫🇷","Main dish","🐟","Provençal fish stew served with rouille and toast.",35.0,"€",false,R.drawable.food_fr022),
 Food("fr018","Brie de Meaux","France","🇫🇷","Cheese","🧀","Soft cow-milk cheese with a white bloomy rind.",8.0,"€",false,R.drawable.food_fr018),
 Food("fr030","Calvados","France","🇫🇷","Drink","🥃","Normandy apple or pear brandy, often served as a digestif.",7.0,"€",false,R.drawable.food_fr030),
 Food("fr015","Camembert de Normandie","France","🇫🇷","Cheese","🧀","Soft-ripened cow-milk cheese with a bloomy rind.",7.0,"€",false,R.drawable.food_fr015),
 Food("fr028","Canelé","France","🇫🇷","Dessert","🧁","Small Bordeaux cake with a dark caramelised crust and custardy centre.",3.0,"€",true,R.drawable.food_fr028),
 Food("fr020","Cassoulet","France","🇫🇷","Main dish","🥘","Slow-baked white bean casserole with meats and sausage.",22.0,"€",false,R.drawable.food_fr020),
 Food("fr035","Chocolat chaud","France","🇫🇷","Drink","☕","Thick French hot chocolate, often served with cream.",6.0,"€",false,R.drawable.food_fr035),
 Food("fr034","Cidre brut","France","🇫🇷","Drink","🍏","Dry apple cider, especially associated with Brittany and Normandy.",6.0,"€",false,R.drawable.food_fr034),
 Food("fr016","Comté","France","🇫🇷","Cheese","🧀","Aged Jura mountain cheese with nutty, savoury notes.",9.0,"€",false,R.drawable.food_fr016),
 Food("fr021","Confit de canard","France","🇫🇷","Main dish","🍗","Duck leg slowly cooked in its own fat, often served with potatoes.",25.0,"€",false,R.drawable.food_fr021),
 Food("fr005","Croque-monsieur","France","🇫🇷","Street food","🥪","Grilled ham and cheese sandwich, often finished with béchamel.",10.0,"€",true,R.drawable.food_fr005),
 Food("fr033","Crémant","France","🇫🇷","Drink","🥂","Traditional-method sparkling wine made outside Champagne.",9.0,"€",false,R.drawable.food_fr033),
 Food("fr01","Crêpe complète","France","🇫🇷","Main dish","🥞","Buckwheat galette with ham, cheese and egg.",12.0,"€",false,R.drawable.food_fr01),
 Food("fr010","Escargots","France","🇫🇷","Snack","🐌","Snails baked with garlic-parsley butter.",14.0,"€",false,R.drawable.food_fr010),
 Food("fr008","Frites fraîches","France","🇫🇷","Snack","🍟","Fresh-cut French fries, often served with a sauce.",5.0,"€",true,R.drawable.food_fr008),
 Food("fr006","Galette-saucisse","France","🇫🇷","Street food","🌭","Grilled sausage wrapped in a buckwheat galette, popular in Brittany.",6.0,"€",true,R.drawable.food_fr006),
 Food("fr009","Gougères","France","🇫🇷","Snack","🧀","Small savoury choux puffs enriched with cheese.",6.0,"€",true,R.drawable.food_fr009),
 Food("fr013","Jambon de Bayonne","France","🇫🇷","Charcuterie","🍖","Salt-cured ham from the southwest, sliced thinly.",10.0,"€",false,R.drawable.food_fr013),
 Food("fr004","Jambon-beurre","France","🇫🇷","Street food","🥖","Baguette sandwich with butter and ham, a Parisian classic.",7.0,"€",true,R.drawable.food_fr004),
 Food("fr032","Kir","France","🇫🇷","Drink","🍷","White wine mixed with crème de cassis.",7.0,"€",true,R.drawable.food_fr032),
 Food("fr02","Kouign-amann","France","🇫🇷","Dessert","🥐","Breton laminated pastry rich in butter and caramelised sugar.",4.0,"€",false,R.drawable.food_fr02),
 Food("fr029","Macaron","France","🇫🇷","Dessert","🍬","Almond meringue sandwich with ganache or buttercream filling.",3.0,"€",true,R.drawable.food_fr029),
 Food("fr007","Pan bagnat","France","🇫🇷","Street food","🥪","Niçois round sandwich filled with tuna, vegetables and olive oil.",9.0,"€",true,R.drawable.food_fr007),
 Food("fr031","Pastis","France","🇫🇷","Drink","🥃","Anise-flavoured aperitif diluted with cold water.",5.0,"€",true,R.drawable.food_fr031),
 Food("fr014","Pâté en croûte","France","🇫🇷","Charcuterie","🥧","Seasoned meat pâté baked inside pastry.",12.0,"€",false,R.drawable.food_fr014),
 Food("fr023","Quiche Lorraine","France","🇫🇷","Main dish","🥧","Savoury custard tart with lardons from Lorraine.",12.0,"€",false,R.drawable.food_fr023),
 Food("fr011","Rillettes","France","🇫🇷","Charcuterie","🍖","Slow-cooked shredded pork or other meat preserved in fat.",9.0,"€",false,R.drawable.food_fr011),
 Food("fr017","Roquefort","France","🇫🇷","Cheese","🧀","Sheep-milk blue cheese matured in natural caves.",8.0,"€",false,R.drawable.food_fr017),
 Food("fr012","Saucisson sec","France","🇫🇷","Charcuterie","🥩","Dry-cured sausage, sliced for an apéritif board.",8.0,"€",true,R.drawable.food_fr012),
 Food("fr03","Socca","France","🇫🇷","Street food","🫓","Thin chickpea-flour pancake from Nice.",5.0,"€",true,R.drawable.food_fr03),
 Food("fr025","Soupe à l’oignon","France","🇫🇷","Main dish","🥣","Onion soup gratinated with bread and cheese.",12.0,"€",false,R.drawable.food_fr025),
 Food("fr026","Tarte Tatin","France","🇫🇷","Dessert","🍎","Upside-down caramelised apple tart.",8.0,"€",false,R.drawable.food_fr026),
 Food("fr024","Tartiflette","France","🇫🇷","Main dish","🥔","Alpine baked potatoes with reblochon, onions and lardons.",18.0,"€",false,R.drawable.food_fr024),
 Food("fr027","Éclair au chocolat","France","🇫🇷","Dessert","🍫","Choux pastry filled with chocolate cream and glazed.",5.0,"€",true,R.drawable.food_fr027),
 Food("gr027","Baklava","Greece","🇬🇷","Dessert","🥮","Layered filo pastry with nuts and honey syrup.",5.0,"€",true,R.drawable.food_gr027),
 Food("gr025","Bougatsa","Greece","🇬🇷","Dessert","🥐","Filo pastry filled with semolina custard or cheese.",4.0,"€",true,R.drawable.food_gr025),
 Food("gr009","Dolmades","Greece","🇬🇷","Meze","🍃","Vine leaves stuffed with rice and herbs, sometimes meat.",7.0,"€",true,R.drawable.food_gr009),
 Food("gr021","Fasolada","Greece","🇬🇷","Main dish","🥣","Traditional white-bean soup with tomato, vegetables and olive oil.",10.0,"€",false,R.drawable.food_gr021),
 Food("gr014","Fava Santorinis","Greece","🇬🇷","Meze","🫛","Creamy yellow split-pea purée from Santorini.",7.0,"€",true,R.drawable.food_gr014),
 Food("gr017","Feta","Greece","🇬🇷","Cheese","🧀","Brined sheep-milk cheese, sometimes with goat milk.",7.0,"€",false,R.drawable.food_gr017),
 Food("gr031","Freddo espresso","Greece","🇬🇷","Drink","🧊","Shaken espresso served cold over ice.",4.0,"€",true,R.drawable.food_gr031),
 Food("gr026","Galaktoboureko","Greece","🇬🇷","Dessert","🍮","Filo-wrapped semolina custard soaked in syrup.",6.0,"€",false,R.drawable.food_gr026),
 Food("gr020","Gemista","Greece","🇬🇷","Main dish","🍅","Tomatoes or peppers stuffed with herbed rice, sometimes meat.",14.0,"€",false,R.drawable.food_gr020),
 Food("gr016","Graviera","Greece","🇬🇷","Cheese","🧀","Greek hard cheese with nutty notes, with regional variations.",9.0,"€",false,R.drawable.food_gr016),
 Food("gr030","Greek coffee","Greece","🇬🇷","Drink","☕","Unfiltered coffee boiled in a briki and served in a small cup.",3.0,"€",true,R.drawable.food_gr030),
 Food("gr013","Grilled octopus","Greece","🇬🇷","Meze","🐙","Chargrilled octopus dressed with olive oil and vinegar.",16.0,"€",false,R.drawable.food_gr013),
 Food("gr003","Gyros pita","Greece","🇬🇷","Street food","🥙","Rotisserie meat wrapped in pita with fries, tomato and sauce.",5.0,"€",true,R.drawable.food_gr003),
 Food("gr023","Horiatiki salad","Greece","🇬🇷","Meze","🥗","Greek village salad with tomato, cucumber, olives and feta.",10.0,"€",true,R.drawable.food_gr023),
 Food("gr015","Kasseri","Greece","🇬🇷","Cheese","🧀","Semi-hard sheep or goat milk cheese.",8.0,"€",false,R.drawable.food_gr015),
 Food("gr028","Kataifi","Greece","🇬🇷","Dessert","🥮","Shredded filo pastry rolled around nuts and soaked in syrup.",6.0,"€",false,R.drawable.food_gr028),
 Food("gr008","Keftedakia","Greece","🇬🇷","Meze","🍖","Small seasoned meatballs served as meze.",8.0,"€",true,R.drawable.food_gr008),
 Food("gr004","Koulouri","Greece","🇬🇷","Street food","🥯","Sesame-coated bread ring sold from street carts.",2.0,"€",true,R.drawable.food_gr004),
 Food("gr007","Loukoumades","Greece","🇬🇷","Street food","🍩","Small fried dough balls drizzled with honey and cinnamon.",5.0,"€",true,R.drawable.food_gr007),
 Food("gr029","Loukoumi","Greece","🇬🇷","Dessert","🍬","Chewy Turkish-influenced Greek confection, often rose or mastic.",4.0,"€",true,R.drawable.food_gr029),
 Food("gr035","Masticha liqueur","Greece","🇬🇷","Drink","🥃","Sweet liqueur flavoured with mastic resin from Chios.",6.0,"€",true,R.drawable.food_gr035),
 Food("gr018","Moussaka","Greece","🇬🇷","Main dish","🍆","Layered aubergine, potato and minced meat topped with béchamel.",16.0,"€",false,R.drawable.food_gr018),
 Food("gr032","Ouzo","Greece","🇬🇷","Drink","🥃","Anise-flavoured spirit traditionally diluted with water.",5.0,"€",true,R.drawable.food_gr032),
 Food("gr019","Pastitsio","Greece","🇬🇷","Main dish","🍝","Baked pasta with spiced minced meat and béchamel.",15.0,"€",false,R.drawable.food_gr019),
 Food("gr034","Retsina","Greece","🇬🇷","Drink","🍷","Greek wine traditionally flavoured with pine resin.",5.0,"€",false,R.drawable.food_gr034),
 Food("gr012","Saganaki","Greece","🇬🇷","Meze","🧀","Cheese pan-fried until golden, often finished with lemon.",8.0,"€",true,R.drawable.food_gr012),
 Food("gr01","Souvlaki","Greece","🇬🇷","Street food","🥙","Grilled meat in pita with tomato, onion and tzatziki.",5.0,"€",true,R.drawable.food_gr01),
 Food("gr002","Souvlaki pita","Greece","🇬🇷","Street food","🥙","Grilled meat skewer tucked into pita with tomato, onion and tzatziki.",5.0,"€",true,R.drawable.food_gr01),
 Food("gr006","Spanakopita","Greece","🇬🇷","Street food","🥬","Filo pie filled with spinach, herbs and feta.",4.0,"€",true,R.drawable.food_gr006),
 Food("gr024","Spanakorizo","Greece","🇬🇷","Main dish","🍚","Rice cooked with spinach, herbs, lemon and olive oil.",12.0,"€",false,R.drawable.food_gr024),
 Food("gr022","Stifado","Greece","🇬🇷","Main dish","🍲","Slow-braised meat stew with small onions and warm spices.",18.0,"€",false,R.drawable.food_gr022),
 Food("gr011","Taramosalata","Greece","🇬🇷","Meze","🥣","Creamy fish-roe dip served with bread.",6.0,"€",true,R.drawable.food_gr011),
 Food("gr005","Tiropita","Greece","🇬🇷","Street food","🥐","Flaky filo pastry filled with feta or other cheese.",3.0,"€",true,R.drawable.food_gr005),
 Food("gr033","Tsipouro","Greece","🇬🇷","Drink","🥃","Grape pomace spirit, with aniseed or without.",5.0,"€",true,R.drawable.food_gr033),
 Food("gr010","Tzatziki","Greece","🇬🇷","Meze","🥣","Yoghurt dip with cucumber, garlic, olive oil and dill.",5.0,"€",true,R.drawable.food_gr010),
 Food("in008","Aloo tikki","India","🇮🇳","Street food","🥔","Spiced potato patties, crisp-fried and served with chutneys.",50.0,"₹",true,R.drawable.food_in008),
 Food("in014","Bhel puri","India","🇮🇳","Snack","🥗","Puffed rice tossed with chutneys, onion, tomato and crunchy sev.",70.0,"₹",true,R.drawable.food_in014),
 Food("in019","Biryani","India","🇮🇳","Main dish","🍚","Fragrant layered rice dish with spices, herbs and meat or vegetables.",250.0,"₹",false,R.drawable.food_in019),
 Food("in017","Butter chicken","India","🇮🇳","Main dish","🍗","Tandoori chicken in a creamy tomato-butter sauce.",280.0,"₹",false,R.drawable.food_in017),
 Food("in018","Chicken tikka","India","🇮🇳","Snack","🍢","Yoghurt-marinated chicken pieces roasted in a tandoor.",220.0,"₹",true,R.drawable.food_in018),
 Food("in009","Chole bhature","India","🇮🇳","Main dish","🍛","Spiced chickpeas with large fried leavened bread.",150.0,"₹",false,R.drawable.food_in009),
 Food("in005","Dabeli","India","🇮🇳","Street food","🥪","Gujarati spiced potato bun with peanuts, pomegranate and chutneys.",50.0,"₹",true,R.drawable.food_in005),
 Food("in020","Dal makhani","India","🇮🇳","Main dish","🥘","Slow-cooked black lentils enriched with butter and cream.",180.0,"₹",false,R.drawable.food_in020),
 Food("in010","Dosa","India","🇮🇳","Street food","🥞","Thin fermented rice-and-lentil crepe, usually served with sambar.",100.0,"₹",true,R.drawable.food_in010),
 Food("in034","Feni","India","🇮🇳","Drink","🥃","Goan spirit distilled from cashew apples or coconut sap.",150.0,"₹",false,R.drawable.food_in034),
 Food("in026","Gulab jamun","India","🇮🇳","Dessert","🍩","Fried milk-solid dumplings soaked in fragrant sugar syrup.",50.0,"₹",true,R.drawable.food_in026),
 Food("in011","Idli","India","🇮🇳","Snack","🍚","Steamed fermented rice-and-lentil cakes with chutney and sambar.",60.0,"₹",true,R.drawable.food_in011),
 Food("in027","Jalebi","India","🇮🇳","Dessert","🍥","Crisp spirals of fermented batter soaked in saffron syrup.",40.0,"₹",true,R.drawable.food_in027),
 Food("in033","Jaljeera","India","🇮🇳","Drink","🥤","Tangy cumin-and-mint spiced water served chilled.",35.0,"₹",true,R.drawable.food_in033),
 Food("in006","Kathi roll","India","🇮🇳","Street food","🌯","Paratha wrap filled with grilled meat, egg or paneer and chutney.",120.0,"₹",true,R.drawable.food_in006),
 Food("in029","Kheer","India","🇮🇳","Dessert","🍚","Rice pudding simmered with milk, cardamom and nuts.",80.0,"₹",false,R.drawable.food_in029),
 Food("in035","Kingfisher beer","India","🇮🇳","Drink","🍺","Popular Indian lager commonly served with snacks and curries.",120.0,"₹",false,R.drawable.food_in035),
 Food("in025","Kulfi","India","🇮🇳","Dessert","🍦","Dense frozen milk dessert flavoured with cardamom, pistachio or saffron.",60.0,"₹",true,R.drawable.food_in025),
 Food("in032","Lassi","India","🇮🇳","Drink","🥛","Yoghurt drink, sweet, salted or fruit-flavoured.",60.0,"₹",true,R.drawable.food_in032),
 Food("in030","Masala chai","India","🇮🇳","Drink","☕","Black tea simmered with milk, sugar and warming spices.",25.0,"₹",true,R.drawable.food_in030),
 Food("in02","Masala Dosa","India","🇮🇳","Main dish","🥞","Crisp fermented rice-and-lentil crêpe with potato masala.",5.0,"₹",true,R.drawable.food_in02),
 Food("in012","Medu vada","India","🇮🇳","Snack","🍩","Savoury fried lentil doughnut with a crisp shell.",60.0,"₹",true,R.drawable.food_in012),
 Food("in031","Nimbu pani","India","🇮🇳","Drink","🍋","Fresh lime water, sweet or salted.",30.0,"₹",true,R.drawable.food_in031),
 Food("in013","Pakora","India","🇮🇳","Street food","🥬","Vegetables or paneer dipped in spiced gram-flour batter and fried.",80.0,"₹",true,R.drawable.food_in013),
 Food("in021","Palak paneer","India","🇮🇳","Main dish","🥬","Paneer cheese cubes in a spiced spinach gravy.",180.0,"₹",false,R.drawable.food_in021),
 Food("in024","Paneer tikka","India","🇮🇳","Snack","🧀","Marinated paneer grilled with peppers and spices.",180.0,"₹",true,R.drawable.food_in024),
 Food("in01","Pani Puri","India","🇮🇳","Street food","🟤","Crisp hollow shells filled with spiced water and potato.",3.0,"₹",true,R.drawable.food_in01),
 Food("in016","Paniyaram","India","🇮🇳","Snack","🍘","Small fermented batter dumplings cooked in a moulded pan.",80.0,"₹",true,R.drawable.food_in016),
 Food("in004","Pav bhaji","India","🇮🇳","Street food","🍞","Spiced mashed vegetable curry served with buttered bread rolls.",120.0,"₹",true,R.drawable.food_in004),
 Food("in028","Rasgulla","India","🇮🇳","Dessert","🍡","Soft cottage-cheese balls in light sugar syrup.",50.0,"₹",true,R.drawable.food_in028),
 Food("in022","Rogan josh","India","🇮🇳","Main dish","🍛","Kashmiri-style aromatic lamb curry.",300.0,"₹",false,R.drawable.food_in022),
 Food("in007","Samosa","India","🇮🇳","Street food","🥟","Crisp pastry triangle filled with spiced potato and peas.",25.0,"₹",true,R.drawable.food_in007),
 Food("in015","Sev puri","India","🇮🇳","Snack","🥣","Small crisp puris topped with potato, chutneys and sev.",70.0,"₹",true,R.drawable.food_in015),
 Food("in023","Thali","India","🇮🇳","Main dish","🍱","Meal platter with several small curries, rice, bread and accompaniments.",250.0,"₹",false,R.drawable.food_in023),
 Food("in003","Vada pav","India","🇮🇳","Street food","🍔","Mumbai potato fritter in a bun with chutneys and dry garlic masala.",40.0,"₹",true,R.drawable.food_in003),
 Food("it042","Amaro","Italy","🇮🇹","Drink","🥃","Herbal bitter liqueur, with regional recipes across Italy.",5.0,"€",true,R.drawable.food_it042),
 Food("it029","Amatriciana","Italy","🇮🇹","Main dish","🍝","Pasta with tomato, guanciale and pecorino from the Lazio tradition.",17.0,"€",false,R.drawable.food_it029),
 Food("it040","Aperol Spritz","Italy","🇮🇹","Drink","🍹","Aperitivo cocktail with bitter orange aperitif, prosecco and soda.",7.0,"€",true,R.drawable.food_it040),
 Food("it01","Arancini","Italy","🇮🇹","Street food","🍘","Crispy fried rice balls with a savoury filling.",4.0,"€",true,R.drawable.food_it01),
 Food("it014","Arrosticini","Italy","🇮🇹","Street food","🍢","Abruzzese grilled mutton skewers, traditionally cooked over coals.",10.0,"€",true,R.drawable.food_it014),
 Food("it033","Bistecca alla Fiorentina","Italy","🇮🇹","Main dish","🥩","Thick Tuscan T-bone steak, generally priced by weight.",45.0,"€",false,R.drawable.food_it033),
 Food("it023","Bresaola","Italy","🇮🇹","Charcuterie","🥩","Air-dried salted beef, thinly sliced, often with lemon and cheese.",9.0,"€",false,R.drawable.food_it023),
 Food("it020","Bruschetta","Italy","🇮🇹","Aperitivo","🍅","Toasted bread rubbed with garlic and topped with tomato or other produce.",5.0,"€",true,R.drawable.food_it020),
 Food("it03","Cacio e Pepe","Italy","🇮🇹","Main dish","🍝","Pasta with pecorino, black pepper and starchy water.",15.0,"€",false,R.drawable.food_it03),
 Food("it038","Cannoli","Italy","🇮🇹","Dessert","🥐","Crisp Sicilian pastry tubes filled with sweetened ricotta.",4.0,"€",true,R.drawable.food_it038),
 Food("it05","Cannoli Siciliani","Italy","🇮🇹","Dessert","🥐","Crisp fried pastry tubes filled with sweet ricotta cream.",4.0,"€",true,R.drawable.food_it038),
 Food("it028","Carbonara","Italy","🇮🇹","Main dish","🍝","Roman pasta with egg, pecorino, guanciale and black pepper.",18.0,"€",false,R.drawable.food_it028),
 Food("it019","Cicchetti","Italy","🇮🇹","Aperitivo","🍢","Venetian small bites served at bacari, varying by counter.",3.0,"€",true,R.drawable.food_it019),
 Food("it037","Crostata","Italy","🇮🇹","Dessert","🥧","Italian tart, often filled with jam or pastry cream.",5.0,"€",true,R.drawable.food_it037),
 Food("it07","Espresso","Italy","🇮🇹","Drink","☕","Short, concentrated coffee traditionally enjoyed standing at the bar.",1.5,"€",true,R.drawable.food_it07),
 Food("it017","Farinata","Italy","🇮🇹","Street food","🫓","Liguria chickpea-flour pancake baked in a very hot oven.",4.0,"€",true,R.drawable.food_it017),
 Food("it09","Focaccia Genovese","Italy","🇮🇹","Street food","🍞","Liguria's olive-oil-rich flatbread with a crisp, dimpled surface.",4.0,"€",true,R.drawable.food_it09),
 Food("it06","Gelato Artigianale","Italy","🇮🇹","Dessert","🍨","Italian-style churned ice cream with dense texture and seasonal flavours.",4.0,"€",true,R.drawable.food_it06),
 Food("it026","Gorgonzola","Italy","🇮🇹","Cheese","🧀","Northern Italian blue cheese, creamy or more piquant when aged.",8.0,"€",false,R.drawable.food_it026),
 Food("it030","Lasagne alla Bolognese","Italy","🇮🇹","Main dish","🍝","Layered fresh pasta with ragù, béchamel and Parmigiano.",18.0,"€",false,R.drawable.food_it030),
 Food("it039","Limoncello","Italy","🇮🇹","Drink","🍋","Lemon liqueur traditionally served chilled after a meal.",4.0,"€",true,R.drawable.food_it039),
 Food("it024","Mortadella","Italy","🇮🇹","Charcuterie","🍖","Bologna cooked pork sausage with cubes of fat and sometimes pistachio.",8.0,"€",false,R.drawable.food_it024),
 Food("it041","Negroni","Italy","🇮🇹","Drink","🍸","Equal-parts gin, vermouth rosso and bitter aperitif cocktail.",10.0,"€",false,R.drawable.food_it041),
 Food("it018","Olive all’ascolana","Italy","🇮🇹","Aperitivo","🫒","Large olives stuffed with meat, breaded and fried.",7.0,"€",true,R.drawable.food_it018),
 Food("it032","Ossobuco","Italy","🇮🇹","Main dish","🍖","Braised veal shank, classically served with saffron risotto.",28.0,"€",false,R.drawable.food_it032),
 Food("it015","Panelle","Italy","🇮🇹","Street food","🫓","Sicilian chickpea-flour fritters, often served in a bun.",4.0,"€",true,R.drawable.food_it015),
 Food("it011","Panzerotto","Italy","🇮🇹","Street food","🥟","Puglian folded fried dough filled with tomato and mozzarella.",5.0,"€",true,R.drawable.food_it011),
 Food("it034","Parmigiana di melanzane","Italy","🇮🇹","Main dish","🍆","Baked layers of aubergine, tomato, mozzarella and parmesan.",16.0,"€",false,R.drawable.food_it034),
 Food("it027","Parmigiano Reggiano","Italy","🇮🇹","Cheese","🧀","Aged granular cow-milk cheese from its protected production area.",9.0,"€",false,R.drawable.food_it027),
 Food("it025","Pecorino Romano","Italy","🇮🇹","Cheese","🧀","Hard salty sheep cheese, widely grated or served in wedges.",8.0,"€",false,R.drawable.food_it025),
 Food("it012","Piadina Romagnola","Italy","🇮🇹","Street food","🫓","Thin griddled flatbread filled with cheese, greens or cured ham.",7.0,"€",true,R.drawable.food_it012),
 Food("it04","Pizza al Taglio","Italy","🇮🇹","Street food","🍕","Roman-style pizza baked in trays and sold by weight or by slice.",5.0,"€",true,R.drawable.food_it04),
 Food("it08","Porchetta","Italy","🇮🇹","Street food","🥪","Herb-roasted pork, often sliced into a crusty sandwich.",8.0,"€",true,R.drawable.food_it08),
 Food("it013","Porchetta sandwich","Italy","🇮🇹","Street food","🥪","Herb-roasted pork sliced into crusty bread.",8.0,"€",true,R.drawable.food_it013),
 Food("it022","Prosciutto di Parma","Italy","🇮🇹","Charcuterie","🍖","Delicately sweet dry-cured ham from Emilia-Romagna.",10.0,"€",false,R.drawable.food_it022),
 Food("it043","Prosecco","Italy","🇮🇹","Drink","🥂","Sparkling wine from Veneto and Friuli production areas.",6.0,"€",false,R.drawable.food_it043),
 Food("it031","Risotto alla Milanese","Italy","🇮🇹","Main dish","🍚","Creamy rice flavoured with saffron and finished with butter and cheese.",20.0,"€",false,R.drawable.food_it031),
 Food("it016","Sfincione","Italy","🇮🇹","Street food","🍕","Palermo thick pizza topped with tomato, onion, anchovy and breadcrumbs.",4.0,"€",true,R.drawable.food_it016),
 Food("it036","Sfogliatella","Italy","🇮🇹","Dessert","🥐","Neapolitan crisp layered pastry filled with ricotta and citrus.",3.0,"€",true,R.drawable.food_it036),
 Food("it02","Supplì","Italy","🇮🇹","Street food","🧀","Fried rice croquette with tomato and melting mozzarella.",3.0,"€",true,R.drawable.food_it02),
 Food("it021","Tagliere di salumi e formaggi","Italy","🇮🇹","Charcuterie","🧀","Sharing board of regional cured meats and cheeses.",18.0,"€",false,R.drawable.food_it021),
 Food("it035","Tiramisù","Italy","🇮🇹","Dessert","🍰","Coffee-soaked savoiardi layered with mascarpone cream and cocoa.",7.0,"€",true,R.drawable.food_it035),
 Food("it010","Trapizzino","Italy","🇮🇹","Street food","🥪","Pocket of Roman pizza bianca filled with braised dishes.",6.0,"€",true,R.drawable.food_it010),
 Food("jp008","Dango","Japan","🇯🇵","Izakaya","🍡","Chewy rice-flour dumplings served on skewers, often with sweet soy glaze.",400.0,"¥",true,R.drawable.food_jp008),
 Food("jp025","Dorayaki","Japan","🇯🇵","Dessert","🥞","Two small pancakes sandwiching sweet azuki bean paste.",350.0,"¥",true,R.drawable.food_jp025),
 Food("jp013","Edamame","Japan","🇯🇵","Izakaya","🫛","Young soybeans steamed and salted, a classic izakaya starter.",500.0,"¥",true,R.drawable.food_jp013),
 Food("jp011","Gyoza","Japan","🇯🇵","Izakaya","🥟","Pan-fried dumplings filled with pork, cabbage and aromatics.",700.0,"¥",true,R.drawable.food_jp011),
 Food("jp031","Highball","Japan","🇯🇵","Drink","🥃","Japanese whisky lengthened with chilled soda water.",700.0,"¥",true,R.drawable.food_jp031),
 Food("jp033","Hojicha","Japan","🇯🇵","Drink","🍵","Roasted green tea with a nutty, low-bitterness flavour.",400.0,"¥",true,R.drawable.food_jp033),
 Food("jp028","Japanese cheesecake","Japan","🇯🇵","Dessert","🍰","Light, airy cheesecake with a delicate soufflé texture.",700.0,"¥",true,R.drawable.food_jp028),
 Food("jp034","Japanese whisky","Japan","🇯🇵","Drink","🥃","Japanese whisky served neat, on the rocks or with water.",1200.0,"¥",false,R.drawable.food_jp034),
 Food("jp007","Karaage","Japan","🇯🇵","Street food","🍗","Japanese-style marinated fried chicken, crisp and juicy.",800.0,"¥",true,R.drawable.food_jp007),
 Food("jp019","Katsu curry","Japan","🇯🇵","Main dish","🍛","Breaded pork cutlet served with Japanese curry and rice.",1400.0,"¥",false,R.drawable.food_jp019),
 Food("jp009","Korokke","Japan","🇯🇵","Street food","🥔","Breaded and fried potato or meat croquette.",300.0,"¥",true,R.drawable.food_jp009),
 Food("jp015","Kushikatsu","Japan","🇯🇵","Street food","🍢","Osaka-style skewers of meat or vegetables coated and deep-fried.",900.0,"¥",true,R.drawable.food_jp015),
 Food("jp027","Matcha soft serve","Japan","🇯🇵","Dessert","🍦","Soft-serve ice cream flavoured with powdered green tea.",600.0,"¥",true,R.drawable.food_jp027),
 Food("jp026","Melonpan","Japan","🇯🇵","Dessert","🍈","Soft sweet bun with a crisp cookie-like crust.",300.0,"¥",true,R.drawable.food_jp026),
 Food("jp010","Menchi-katsu","Japan","🇯🇵","Street food","🥩","Breaded deep-fried minced-meat cutlet.",400.0,"¥",true,R.drawable.food_jp010),
 Food("jp023","Miso soup","Japan","🇯🇵","Izakaya","🥣","Dashi broth with fermented soybean paste, tofu and seaweed.",350.0,"¥",true,R.drawable.food_jp023),
 Food("jp024","Mochi","Japan","🇯🇵","Dessert","🍡","Soft pounded rice cake, plain or filled with sweet bean paste.",400.0,"¥",true,R.drawable.food_jp024),
 Food("jp005","Okonomiyaki","Japan","🇯🇵","Street food","🥞","Savory griddled pancake with cabbage and regional toppings.",1200.0,"¥",true,R.drawable.food_jp005),
 Food("jp02","Onigiri","Japan","🇯🇵","Izakaya","🍙","Rice triangle, commonly wrapped in nori.",3.0,"¥",false,R.drawable.food_jp02),
 Food("jp021","Oyakodon","Japan","🇯🇵","Main dish","🍚","Chicken and egg simmered in seasoned dashi over rice.",1100.0,"¥",false,R.drawable.food_jp021),
 Food("jp03","Ramen","Japan","🇯🇵","Main dish","🍜","Noodle soup with a deeply flavoured broth.",14.0,"¥",false,R.drawable.food_jp03),
 Food("jp032","Ramune","Japan","🇯🇵","Drink","🥤","Citrus-flavoured soda in a distinctive marble-stopper bottle.",300.0,"¥",true,R.drawable.food_jp032),
 Food("jp029","Sake","Japan","🇯🇵","Drink","🍶","Japanese rice wine; try a small pour chilled or warm.",900.0,"¥",true,R.drawable.food_jp029),
 Food("jp018","Soba","Japan","🇯🇵","Main dish","🍜","Buckwheat noodles served hot or cold, often with dipping sauce.",1200.0,"¥",false,R.drawable.food_jp018),
 Food("jp04","Taiyaki","Japan","🇯🇵","Dessert","🐟","Fish-shaped cake, often filled with sweet red bean.",4.0,"¥",true,R.drawable.food_jp04),
 Food("jp01","Takoyaki","Japan","🇯🇵","Street food","🐙","Round batter bites filled with octopus, sauce and bonito.",7.0,"¥",true,R.drawable.food_jp01),
 Food("jp012","Tamagoyaki","Japan","🇯🇵","Izakaya","🍳","Layered Japanese rolled omelette, sometimes served on a stick.",500.0,"¥",true,R.drawable.food_jp012),
 Food("jp020","Tonkatsu","Japan","🇯🇵","Main dish","🍖","Panko-crusted pork cutlet, usually served with cabbage.",1500.0,"¥",false,R.drawable.food_jp020),
 Food("jp014","Tsukemono","Japan","🇯🇵","Izakaya","🥒","Japanese pickles served as a small side or palate cleanser.",500.0,"¥",true,R.drawable.food_jp014),
 Food("jp017","Udon","Japan","🇯🇵","Main dish","🍲","Thick wheat noodles served hot in broth or chilled with dipping sauce.",1100.0,"¥",false,R.drawable.food_jp017),
 Food("jp030","Umeshu","Japan","🇯🇵","Drink","🍑","Sweet plum liqueur, often served over ice or with soda.",700.0,"¥",true,R.drawable.food_jp030),
 Food("jp022","Unagi-don","Japan","🇯🇵","Main dish","🐟","Grilled eel glazed with sweet soy sauce over rice.",2500.0,"¥",false,R.drawable.food_jp022),
 Food("jp016","Yakisoba","Japan","🇯🇵","Street food","🍜","Wok-fried noodles with vegetables, sauce and optional pork.",900.0,"¥",true,R.drawable.food_jp016),
 Food("jp006","Yakitori","Japan","🇯🇵","Izakaya","🍢","Charcoal-grilled chicken skewers, often seasoned with salt or tare.",700.0,"¥",true,R.drawable.food_jp006),
 Food("mx032","Agua de Jamaica","Mexico","🇲🇽","Drink","🌺","Chilled hibiscus infusion, lightly sweetened.",30.0,"MX$",true,R.drawable.food_mx032),
 Food("mx020","Aguachile","Mexico","🇲🇽","Main dish","🦐","Raw shrimp cured in lime with chilli, cucumber and onion.",180.0,"MX$",false,R.drawable.food_mx020),
 Food("mx029","Ate de membrillo","Mexico","🇲🇽","Dessert","🍐","Firm quince paste, often paired with cheese.",70.0,"MX$",false,R.drawable.food_mx029),
 Food("mx021","Ceviche estilo mexicano","Mexico","🇲🇽","Snack","🐟","Seafood cured in citrus with tomato, onion, coriander and chilli.",140.0,"MX$",true,R.drawable.food_mx021),
 Food("mx023","Chapulines","Mexico","🇲🇽","Snack","🦗","Toasted seasoned grasshoppers, a traditional Oaxacan snack.",90.0,"MX$",true,R.drawable.food_mx023),
 Food("mx022","Chicharrón","Mexico","🇲🇽","Snack","🐖","Crispy fried pork skin, eaten plain or with salsa.",45.0,"MX$",true,R.drawable.food_mx022),
 Food("mx014","Chilaquiles","Mexico","🇲🇽","Main dish","🍳","Tortilla chips simmered in salsa and topped with crema and cheese.",100.0,"MX$",false,R.drawable.food_mx014),
 Food("mx018","Chiles en nogada","Mexico","🇲🇽","Main dish","🌶️","Poblano pepper stuffed with picadillo and topped with walnut sauce.",220.0,"MX$",false,R.drawable.food_mx018),
 Food("mx03","Churros","Mexico","🇲🇽","Dessert","🍩","Fried dough sticks rolled in sugar.",4.0,"MX$",true,R.drawable.food_mx03),
 Food("mx017","Cochinita pibil","Mexico","🇲🇽","Main dish","🐖","Yucatán slow-roasted achiote-marinated pork, often served in tacos.",140.0,"MX$",false,R.drawable.food_mx017),
 Food("mx028","Concha","Mexico","🇲🇽","Dessert","🥯","Sweet enriched bun with a patterned sugar crust.",25.0,"MX$",true,R.drawable.food_mx028),
 Food("mx02","Elote","Mexico","🇲🇽","Street food","🌽","Corn with mayonnaise, cheese, lime and chilli.",3.5,"MX$",true,R.drawable.food_mx02),
 Food("mx019","Enchiladas verdes","Mexico","🇲🇽","Main dish","🌯","Tortillas filled and covered in green tomatillo salsa.",130.0,"MX$",false,R.drawable.food_mx019),
 Food("mx009","Esquites","Mexico","🇲🇽","Street food","🌽","Cup of corn kernels with lime, chilli, mayonnaise and cheese.",45.0,"MX$",true,R.drawable.food_mx009),
 Food("mx011","Gorditas","Mexico","🇲🇽","Street food","🫓","Thick masa cakes split and filled with beans, meat or cheese.",45.0,"MX$",true,R.drawable.food_mx011),
 Food("mx024","Guacamole","Mexico","🇲🇽","Snack","🥑","Avocado mashed with lime, onion, coriander and chilli.",90.0,"MX$",true,R.drawable.food_mx024),
 Food("mx031","Horchata","Mexico","🇲🇽","Drink","🥛","Sweet rice-based drink flavoured with cinnamon.",35.0,"MX$",true,R.drawable.food_mx031),
 Food("mx034","Mezcal","Mexico","🇲🇽","Drink","🥃","Agave spirit with smoky or mineral regional character.",100.0,"MX$",false,R.drawable.food_mx034),
 Food("mx036","Michelada","Mexico","🇲🇽","Drink","🍺","Beer mixed with lime, sauces, salt and chilli.",90.0,"MX$",true,R.drawable.food_mx036),
 Food("mx015","Mole poblano","Mexico","🇲🇽","Main dish","🍗","Chicken or turkey with complex chilli, spice, seed and chocolate sauce.",180.0,"MX$",false,R.drawable.food_mx015),
 Food("mx027","Pan de muerto","Mexico","🇲🇽","Dessert","🍞","Soft anise-scented bread traditionally baked for Day of the Dead.",45.0,"MX$",true,R.drawable.food_mx027),
 Food("mx016","Pozole","Mexico","🇲🇽","Main dish","🍲","Hominy and meat soup garnished with cabbage, radish and lime.",130.0,"MX$",false,R.drawable.food_mx016),
 Food("mx010","Quesadilla","Mexico","🇲🇽","Street food","🫓","Folded tortilla with melted cheese and optional fillings.",55.0,"MX$",true,R.drawable.food_mx010),
 Food("mx026","Queso Cotija","Mexico","🇲🇽","Cheese","🧀","Salty aged crumbly cheese used as a finishing topping.",90.0,"MX$",false,R.drawable.food_mx026),
 Food("mx025","Queso Oaxaca","Mexico","🇲🇽","Cheese","🧀","Stringy, mild cheese from Oaxaca, pulled into ribbons.",100.0,"MX$",false,R.drawable.food_mx025),
 Food("mx012","Sopes","Mexico","🇲🇽","Street food","🫓","Small thick masa bases with pinched edges and savoury toppings.",45.0,"MX$",true,R.drawable.food_mx012),
 Food("mx01","Tacos al Pastor","Mexico","🇲🇽","Street food","🌮","Chilli-marinated pork tacos with pineapple and salsa.",4.0,"MX$",true,R.drawable.food_mx01),
 Food("mx005","Tacos de Barbacoa","Mexico","🇲🇽","Street food","🌮","Slow-cooked meat, traditionally lamb or beef, served in corn tortillas.",55.0,"MX$",true,R.drawable.food_mx005),
 Food("mx006","Tacos de Birria","Mexico","🇲🇽","Street food","🌮","Rich stewed meat tacos, often served with a dipping consommé.",65.0,"MX$",true,R.drawable.food_mx006),
 Food("mx004","Tacos de Carnitas","Mexico","🇲🇽","Street food","🌮","Slow-cooked pork, chopped and served with salsa, onion and coriander.",45.0,"MX$",true,R.drawable.food_mx004),
 Food("mx008","Tamales","Mexico","🇲🇽","Street food","🫔","Steamed masa parcels wrapped in corn husks or banana leaves.",35.0,"MX$",true,R.drawable.food_mx008),
 Food("mx033","Tepache","Mexico","🇲🇽","Drink","🍍","Lightly fermented pineapple drink, usually low in alcohol.",40.0,"MX$",true,R.drawable.food_mx033),
 Food("mx035","Tequila","Mexico","🇲🇽","Drink","🥃","Blue-agave spirit, best sipped slowly rather than shot by default.",100.0,"MX$",false,R.drawable.food_mx035),
 Food("mx007","Tlayuda","Mexico","🇲🇽","Street food","🫓","Large crisp Oaxacan tortilla topped with beans, cheese and meat.",110.0,"MX$",true,R.drawable.food_mx007),
 Food("mx013","Tostadas","Mexico","🇲🇽","Snack","🥑","Crisp tortillas topped with beans, seafood, meat or vegetables.",60.0,"MX$",true,R.drawable.food_mx013),
 Food("mx030","Tres leches cake","Mexico","🇲🇽","Dessert","🍰","Sponge cake soaked in three kinds of milk.",75.0,"MX$",false,R.drawable.food_mx030),
 Food("pe020","Ají de gallina","Peru","🇵🇪","Main dish","🍗","Shredded chicken in creamy ají amarillo and walnut sauce.",25.0,"S/",false,R.drawable.food_pe020),
 Food("pe029","Alfajores","Peru","🇵🇪","Dessert","🍪","Soft biscuits sandwiched with manjar blanco.",6.0,"S/",true,R.drawable.food_pe029),
 Food("pe01","Anticuchos","Peru","🇵🇪","Street food","🍢","Grilled skewers, traditionally made with beef heart.",18.0,"S/",true,R.drawable.food_pe01),
 Food("pe021","Arroz con pato","Peru","🇵🇪","Main dish","🦆","Northern Peruvian duck and coriander rice.",32.0,"S/",false,R.drawable.food_pe021),
 Food("pe05","Causa Limeña","Peru","🇵🇪","Snack","🥔","Layered cold yellow-potato mash with lime, ají and a chicken or seafood filling.",22.0,"S/",false,R.drawable.food_pe05),
 Food("pe02","Ceviche","Peru","🇵🇪","Main dish","🐟","Fresh fish cured in lime with onion and chilli.",45.0,"S/",false,R.drawable.food_mx021),
 Food("pe018","Ceviche clásico","Peru","🇵🇪","Main dish","🐟","Fresh fish cured in lime with red onion, ají and coriander.",35.0,"S/",false,R.drawable.food_mx021),
 Food("pe07","Chicha Morada","Peru","🇵🇪","Drink","🥤","Refreshing purple-corn drink simmered with fruit, cinnamon and cloves.",8.0,"S/",true,R.drawable.food_pe07),
 Food("pe025","Chicharrón de pescado","Peru","🇵🇪","Snack","🐟","Bite-sized battered and fried fish, often with lime and salsa criolla.",24.0,"S/",true,R.drawable.food_pe025),
 Food("pe017","Chifles","Peru","🇵🇪","Snack","🍌","Thin fried green plantain chips, especially common in the north.",5.0,"S/",true,R.drawable.food_pe017),
 Food("pe033","Chilcano de pisco","Peru","🇵🇪","Drink","🍹","Refreshing pisco highball with ginger ale and lime.",20.0,"S/",false,R.drawable.food_pe033),
 Food("pe012","Choclo con queso","Peru","🇵🇪","Snack","🌽","Large-kernel Andean corn served with fresh cheese.",8.0,"S/",true,R.drawable.food_pe012),
 Food("pe035","Cusqueña beer","Peru","🇵🇪","Drink","🍺","Peruvian lager or dark beer brand, commonly ordered with food.",10.0,"S/",true,R.drawable.food_pe035),
 Food("pe030","Emoliente","Peru","🇵🇪","Drink","🌿","Warm herbal street drink with barley, herbs and lime.",5.0,"S/",true,R.drawable.food_pe030),
 Food("pe014","Humitas","Peru","🇵🇪","Snack","🌽","Fresh corn mixture steamed in corn husks, sweet or savoury.",8.0,"S/",true,R.drawable.food_pe014),
 Food("pe031","Inca Kola","Peru","🇵🇪","Drink","🥤","Bright golden Peruvian soda with a distinctive sweet flavour.",5.0,"S/",true,R.drawable.food_pe031),
 Food("pe04","Lomo Saltado","Peru","🇵🇪","Main dish","🥩","Stir-fried beef with tomato, onion, soy sauce and chips, served with rice.",38.0,"S/",false,R.drawable.food_pe04),
 Food("pe027","Mazamorra morada","Peru","🇵🇪","Dessert","🍇","Purple-corn pudding with fruit and spices.",8.0,"S/",true,R.drawable.food_pe027),
 Food("pe06","Papa a la Huancaína","Peru","🇵🇪","Snack","🥔","Boiled potatoes covered with a creamy ají amarillo and cheese sauce.",18.0,"S/",false,R.drawable.food_pe06),
 Food("pe010","Papa rellena","Peru","🇵🇪","Street food","🥔","Mashed potato parcel stuffed with seasoned beef and fried.",10.0,"S/",true,R.drawable.food_pe010),
 Food("pe03","Picarones","Peru","🇵🇪","Dessert","🍩","Squash and sweet-potato doughnuts with syrup.",12.0,"S/",true,R.drawable.food_pe03),
 Food("pe028","Picarones with chancaca","Peru","🇵🇪","Dessert","🍩","Squash-and-sweet-potato doughnuts drenched in dark syrup.",8.0,"S/",true,R.drawable.food_pe03),
 Food("pe034","Pisco","Peru","🇵🇪","Drink","🥃","Peruvian grape brandy, often tasted neat or in cocktails.",18.0,"S/",false,R.drawable.food_pe034),
 Food("pe032","Pisco sour","Peru","🇵🇪","Drink","🍸","Pisco cocktail shaken with lime, syrup, egg white and bitters.",22.0,"S/",false,R.drawable.food_pe032),
 Food("pe024","Pollo a la brasa","Peru","🇵🇪","Main dish","🍗","Charcoal-roasted marinated chicken with fries and sauces.",28.0,"S/",false,R.drawable.food_pe024),
 Food("pe026","Queso helado","Peru","🇵🇪","Dessert","🍨","Arequipa frozen milk dessert flavoured with cinnamon and coconut.",8.0,"S/",true,R.drawable.food_pe026),
 Food("pe09","Rocoto Relleno","Peru","🇵🇪","Main dish","🌶️","Arequipa's spicy rocoto pepper stuffed with seasoned meat and cheese.",32.0,"S/",false,R.drawable.food_pe09),
 Food("pe011","Salchipapas","Peru","🇵🇪","Street food","🍟","Sliced sausage and fries topped with sauces.",12.0,"S/",true,R.drawable.food_pe011),
 Food("pe022","Seco de res","Peru","🇵🇪","Main dish","🍲","Beef slowly braised with coriander and served with beans and rice.",28.0,"S/",false,R.drawable.food_pe022),
 Food("pe08","Suspiro a la Limeña","Peru","🇵🇪","Dessert","🍮","Silky manjar blanco custard topped with a port-flavoured meringue.",16.0,"S/",false,R.drawable.food_pe08),
 Food("pe023","Tacu tacu","Peru","🇵🇪","Main dish","🍚","Crisped rice-and-bean cake, often served with steak or seafood.",25.0,"S/",false,R.drawable.food_pe023),
 Food("pe013","Tamales peruanos","Peru","🇵🇪","Street food","🫔","Seasoned corn dough parcels steamed in banana or corn leaves.",8.0,"S/",true,R.drawable.food_pe013),
 Food("pe015","Tequeños","Peru","🇵🇪","Snack","🧀","Fried pastry sticks filled with cheese, often served with avocado sauce.",12.0,"S/",true,R.drawable.food_pe015),
 Food("pe019","Tiradito","Peru","🇵🇪","Main dish","🐟","Sashimi-like raw fish slices dressed with a sharp ají-lime sauce.",35.0,"S/",false,R.drawable.food_pe019),
 Food("pe016","Yuca frita","Peru","🇵🇪","Snack","🍟","Fried cassava sticks with a dipping sauce.",10.0,"S/",true,R.drawable.food_pe016),
 Food("kr030"," sujeonggwa","South Korea","🇰🇷","Drink","🍵","Sweet cinnamon and dried-persimmon punch served chilled or warm.",4000.0,"₩",true,R.drawable.food_kr030),
 Food("kr022","Banchan","South Korea","🇰🇷","Snack","🥬","Small side dishes served with a Korean meal, often including kimchi.",6000.0,"₩",true,R.drawable.food_kr022),
 Food("kr014","Bibimbap","South Korea","🇰🇷","Main dish","🍚","Rice bowl topped with vegetables, egg and gochujang.",11000.0,"₩",false,R.drawable.food_kr014),
 Food("kr025","Bingsu","South Korea","🇰🇷","Dessert","🍧","Shaved-ice dessert topped with fruit, beans or condensed milk.",12000.0,"₩",false,R.drawable.food_kr025),
 Food("kr031","Bokbunja-ju","South Korea","🇰🇷","Drink","🍷","Korean black-raspberry wine.",12000.0,"₩",false,R.drawable.food_kr031),
 Food("kr011","Bossam","South Korea","🇰🇷","Main dish","🐖","Sliced boiled pork wrapped in leaves with kimchi and condiments.",25000.0,"₩",false,R.drawable.food_kr011),
 Food("kr012","Bulgogi","South Korea","🇰🇷","Main dish","🥩","Thin marinated beef grilled or stir-fried.",18000.0,"₩",false,R.drawable.food_kr012),
 Food("kr006","Bungeoppang","South Korea","🇰🇷","Street food","🐟","Fish-shaped pastry commonly filled with sweet red bean paste.",2000.0,"₩",true,R.drawable.food_kr006),
 Food("kr020","Dakgalbi","South Korea","🇰🇷","Main dish","🍗","Spicy stir-fried chicken with cabbage and rice cakes.",15000.0,"₩",false,R.drawable.food_kr020),
 Food("kr028","Dalgona","South Korea","🇰🇷","Dessert","🍬","Brittle caramelised sugar candy with a pressed pattern.",2000.0,"₩",true,R.drawable.food_kr028),
 Food("kr017","Doenjang jjigae","South Korea","🇰🇷","Main dish","🍲","Fermented soybean-paste stew with tofu and vegetables.",9000.0,"₩",false,R.drawable.food_kr017),
 Food("kr003","Eomuk","South Korea","🇰🇷","Street food","🍢","Fish cakes served on skewers in a hot anchovy broth.",3000.0,"₩",true,R.drawable.food_kr003),
 Food("kr004","Gimbap","South Korea","🇰🇷","Street food","🍙","Seaweed rice rolls filled with vegetables, egg and optional meat.",4500.0,"₩",true,R.drawable.food_kr004),
 Food("kr01","Hotteok","South Korea","🇰🇷","Street food","🥞","Pan-fried sweet pancake with brown sugar and nuts.",3.0,"₩",true,R.drawable.food_kr01),
 Food("kr027","Hotteok sweet pancake","South Korea","🇰🇷","Dessert","🥞","Street-style griddled pancake with syrupy nut filling.",2500.0,"₩",true,R.drawable.food_kr01),
 Food("kr023","Jeotgal","South Korea","🇰🇷","Snack","🐟","Salted and fermented seafood condiment, served in small portions.",5000.0,"₩",false,R.drawable.food_kr023),
 Food("kr018","Jjajangmyeon","South Korea","🇰🇷","Main dish","🍜","Noodles with thick black-bean sauce, pork and vegetables.",9000.0,"₩",false,R.drawable.food_kr018),
 Food("kr024","Kimchi","South Korea","🇰🇷","Snack","🥬","Fermented seasoned vegetables, most commonly napa cabbage.",5000.0,"₩",true,R.drawable.food_kr024),
 Food("kr010","Kimchi jeon","South Korea","🇰🇷","Snack","🥞","Pan-fried pancake made with chopped kimchi.",10000.0,"₩",true,R.drawable.food_kr010),
 Food("kr015","Kimchi jjigae","South Korea","🇰🇷","Main dish","🍲","Kimchi stew with tofu and pork or tuna.",9000.0,"₩",false,R.drawable.food_kr015),
 Food("kr034","Korean beer","South Korea","🇰🇷","Drink","🍺","Light lager commonly paired with fried chicken.",5000.0,"₩",false,R.drawable.food_kr034),
 Food("kr007","Korean corn dog","South Korea","🇰🇷","Street food","🌭","Battered sausage or cheese on a stick, often coated in potato cubes.",5000.0,"₩",true,R.drawable.food_kr007),
 Food("kr021","Korean fried chicken","South Korea","🇰🇷","Main dish","🍗","Crisp double-fried chicken glazed or seasoned.",20000.0,"₩",false,R.drawable.food_kr021),
 Food("kr033","Makgeolli","South Korea","🇰🇷","Drink","🍶","Milky lightly sparkling fermented rice wine.",5000.0,"₩",false,R.drawable.food_kr033),
 Food("kr008","Mandu","South Korea","🇰🇷","Snack","🥟","Korean dumplings steamed, boiled or pan-fried.",7000.0,"₩",true,R.drawable.food_kr008),
 Food("kr019","Naengmyeon","South Korea","🇰🇷","Main dish","🍜","Chilled buckwheat noodles in icy broth or spicy sauce.",11000.0,"₩",false,R.drawable.food_kr019),
 Food("kr009","Pajeon","South Korea","🇰🇷","Snack","🥞","Savoury scallion pancake, sometimes with seafood.",12000.0,"₩",true,R.drawable.food_kr009),
 Food("kr013","Samgyeopsal","South Korea","🇰🇷","Main dish","🥓","Grilled pork belly cooked at the table with lettuce and sauces.",18000.0,"₩",false,R.drawable.food_kr013),
 Food("kr029","Sikhye","South Korea","🇰🇷","Drink","🥤","Sweet rice drink with floating grains of cooked rice.",3000.0,"₩",true,R.drawable.food_kr029),
 Food("kr032","Soju","South Korea","🇰🇷","Drink","🍶","Korean distilled spirit commonly shared with food.",5000.0,"₩",false,R.drawable.food_kr032),
 Food("kr016","Sundubu jjigae","South Korea","🇰🇷","Main dish","🍲","Spicy soft-tofu stew served bubbling hot.",10000.0,"₩",false,R.drawable.food_kr016),
 Food("kr002","Tteokbokki","South Korea","🇰🇷","Street food","🌶️","Chewy rice cakes simmered in sweet-spicy gochujang sauce.",5000.0,"₩",true,R.drawable.food_kr002),
 Food("kr005","Twigim","South Korea","🇰🇷","Street food","🍤","Assorted vegetables or seafood dipped in batter and deep-fried.",5000.0,"₩",true,R.drawable.food_kr005),
 Food("kr026","Yakgwa","South Korea","🇰🇷","Dessert","🍯","Honey-ginger wheat-cookie confection.",3000.0,"₩",true,R.drawable.food_kr026),
 Food("es003","Bocadillo de calamares","Spain","🇪🇸","Street food","🥖","Crusty baguette filled with battered fried squid, a Madrid classic.",9.0,"€",true,R.drawable.food_es003),
 Food("es011","Boquerones en vinagre","Spain","🇪🇸","Tapas","🐟","Anchovies cured in vinegar, garlic and parsley.",9.0,"€",true,R.drawable.food_es011),
 Food("es017","Cabrales","Spain","🇪🇸","Cheese","🧀","Asturian blue cheese matured in limestone caves.",9.0,"€",false,R.drawable.food_es017),
 Food("es032","Cava","Spain","🇪🇸","Drink","🥂","Traditional-method sparkling wine from Catalonia.",7.0,"€",false,R.drawable.food_es032),
 Food("es013","Chorizo ibérico","Spain","🇪🇸","Charcuterie","🌭","Paprika-seasoned cured pork sausage.",9.0,"€",false,R.drawable.food_es013),
 Food("es02","Churros con Chocolate","Spain","🇪🇸","Dessert","🍫","Fried dough dipped into thick hot chocolate.",5.0,"€",false,R.drawable.food_mx03),
 Food("es035","Clara","Spain","🇪🇸","Drink","🍺","Beer mixed with lemon soda, a refreshing bar order.",4.0,"€",true,R.drawable.food_es035),
 Food("es022","Cocido madrileño","Spain","🇪🇸","Main dish","🍲","Madrid chickpea stew served in several courses.",20.0,"€",false,R.drawable.food_es022),
 Food("es027","Crema catalana","Spain","🇪🇸","Dessert","🍮","Catalan custard with a thin burnt-sugar crust.",6.0,"€",false,R.drawable.food_es027),
 Food("es006","Croquetas","Spain","🇪🇸","Tapas","🥟","Crisp béchamel-based bites, commonly filled with ham or cod.",9.0,"€",true,R.drawable.food_es006),
 Food("es029","Ensaimada","Spain","🇪🇸","Dessert","🥐","Mallorcan spiral pastry made with enriched laminated dough.",5.0,"€",true,R.drawable.food_es029),
 Food("es021","Fabada asturiana","Spain","🇪🇸","Main dish","🥘","Asturian white-bean stew with chorizo, morcilla and pork.",18.0,"€",false,R.drawable.food_es021),
 Food("es019","Fideuà","Spain","🇪🇸","Main dish","🍤","Catalan seafood dish made with short noodles instead of rice.",22.0,"€",false,R.drawable.food_es019),
 Food("es007","Gambas al ajillo","Spain","🇪🇸","Tapas","🦐","Prawns sizzling in olive oil, garlic and chilli.",14.0,"€",true,R.drawable.food_pt47),
 Food("es024","Gazpacho","Spain","🇪🇸","Tapas","🥣","Cold Andalusian tomato and vegetable soup.",7.0,"€",true,R.drawable.food_es024),
 Food("es009","Gilda","Spain","🇪🇸","Tapas","🫒","Basque pintxo skewer of olive, guindilla pepper and anchovy.",3.0,"€",true,R.drawable.food_es009),
 Food("es030","Horchata de chufa","Spain","🇪🇸","Drink","🥛","Valencian chilled tiger-nut drink.",4.0,"€",true,R.drawable.food_es030),
 Food("es016","Idiazabal","Spain","🇪🇸","Cheese","🧀","Basque/Navarre sheep cheese, sometimes lightly smoked.",10.0,"€",false,R.drawable.food_es016),
 Food("es012","Jamón ibérico","Spain","🇪🇸","Charcuterie","🍖","Acorn-fed or other Iberian cured ham, thinly sliced.",18.0,"€",false,R.drawable.food_es012),
 Food("es014","Lomo embuchado","Spain","🇪🇸","Charcuterie","🥩","Cured pork loin seasoned with paprika and garlic.",10.0,"€",false,R.drawable.food_es014),
 Food("es015","Manchego","Spain","🇪🇸","Cheese","🧀","Sheep-milk cheese from La Mancha, aged to different intensities.",9.0,"€",false,R.drawable.food_es015),
 Food("es018","Paella valenciana","Spain","🇪🇸","Main dish","🥘","Valencian rice with chicken, rabbit, green beans and saffron.",22.0,"€",false,R.drawable.food_es018),
 Food("es008","Pan con tomate","Spain","🇪🇸","Tapas","🍅","Toasted bread rubbed with ripe tomato, olive oil and salt.",4.0,"€",true,R.drawable.food_es008),
 Food("es005","Patatas bravas","Spain","🇪🇸","Tapas","🥔","Fried potato chunks with spicy brava sauce and often aioli.",7.0,"€",true,R.drawable.food_es005),
 Food("es010","Pimientos de padrón","Spain","🇪🇸","Tapas","🌶️","Small green peppers blistered in oil and sprinkled with salt.",8.0,"€",true,R.drawable.food_es010),
 Food("es004","Pincho de tortilla","Spain","🇪🇸","Tapas","🥔","Slice of Spanish potato omelette served as a bar snack.",4.0,"€",true,R.drawable.food_es004),
 Food("es025","Pisto manchego","Spain","🇪🇸","Main dish","🍅","Slow-cooked peppers, tomato, courgette and onion, often with egg.",14.0,"€",false,R.drawable.food_es025),
 Food("es020","Pulpo a feira","Spain","🇪🇸","Main dish","🐙","Galician octopus with paprika, olive oil and potatoes.",18.0,"€",false,R.drawable.food_es020),
 Food("es023","Salmorejo","Spain","🇪🇸","Tapas","🥣","Thick chilled tomato and bread soup topped with egg and ham.",8.0,"€",true,R.drawable.food_es023),
 Food("es033","Sidra asturiana","Spain","🇪🇸","Drink","🍏","Asturian cider poured from height to aerate.",5.0,"€",true,R.drawable.food_es033),
 Food("es026","Tarta de Santiago","Spain","🇪🇸","Dessert","🍰","Galician almond cake marked with the cross of Saint James.",6.0,"€",false,R.drawable.food_es026),
 Food("es034","Tinto de verano","Spain","🇪🇸","Drink","🍷","Red wine mixed with lemon soda and served over ice.",5.0,"€",true,R.drawable.food_es034),
 Food("es01","Tortilla de Patatas","Spain","🇪🇸","Tapas","🍳","Spanish omelette with potato and often onion.",5.0,"€",true,R.drawable.food_es01),
 Food("es028","Turrón","Spain","🇪🇸","Dessert","🍬","Spanish almond nougat, especially associated with Christmas.",8.0,"€",true,R.drawable.food_es028),
 Food("es031","Vermut","Spain","🇪🇸","Drink","🍷","Spanish vermouth served over ice with an olive or citrus.",5.0,"€",true,R.drawable.food_es031),
 Food("th019","Boat noodles","Thailand","🇹🇭","Main dish","🍜","Small bowls of intensely flavoured noodle soup.",70.0,"฿",true,R.drawable.food_th019),
 Food("th028","Cha manao","Thailand","🇹🇭","Drink","🍋","Iced Thai tea with lime, usually without milk.",45.0,"฿",true,R.drawable.food_th028),
 Food("th030","Coconut water","Thailand","🇹🇭","Drink","🥥","Fresh young coconut served chilled.",50.0,"฿",true,R.drawable.food_th030),
 Food("th010","Gai tod","Thailand","🇹🇭","Street food","🍗","Thai-style fried chicken, often with crispy garlic.",80.0,"฿",true,R.drawable.food_th010),
 Food("th015","Green curry","Thailand","🇹🇭","Main dish","🍛","Coconut curry with green chilli paste, vegetables and meat.",140.0,"฿",false,R.drawable.food_th015),
 Food("th025","Khanom chan","Thailand","🇹🇭","Dessert","🍰","Layered steamed coconut-and-tapioca sweet.",40.0,"฿",true,R.drawable.food_th025),
 Food("th012","Khanom krok","Thailand","🇹🇭","Street food","🥥","Small coconut-rice pancakes cooked in a dimpled pan.",40.0,"฿",true,R.drawable.food_th012),
 Food("th004","Khao man gai","Thailand","🇹🇭","Street food","🍚","Poached chicken with fragrant rice, broth and ginger-chilli sauce.",80.0,"฿",true,R.drawable.food_th004),
 Food("th017","Khao soi","Thailand","🇹🇭","Main dish","🍜","Northern curry noodle soup topped with crispy noodles.",120.0,"฿",false,R.drawable.food_th017),
 Food("th023","Kluay tod","Thailand","🇹🇭","Street food","🍌","Battered deep-fried banana fritters.",40.0,"฿",true,R.drawable.food_th023),
 Food("th020","Larb","Thailand","🇹🇭","Snack","🥗","Minced meat salad with lime, herbs, toasted rice and chilli.",120.0,"฿",false,R.drawable.food_th020),
 Food("th01","Mango Sticky Rice","Thailand","🇹🇭","Dessert","🥭","Sweet coconut sticky rice with ripe mango.",5.0,"฿",true,R.drawable.food_th01),
 Food("th016","Massaman curry","Thailand","🇹🇭","Main dish","🍛","Mild rich curry with spices, potatoes and peanuts.",160.0,"฿",false,R.drawable.food_th016),
 Food("th032","Mekhong","Thailand","🇹🇭","Drink","🥃","Thai spirit traditionally made from sugarcane and rice.",100.0,"฿",false,R.drawable.food_th032),
 Food("th005","Moo ping","Thailand","🇹🇭","Street food","🍢","Grilled marinated pork skewers, commonly eaten with sticky rice.",20.0,"฿",true,R.drawable.food_th005),
 Food("th029","Nam manao","Thailand","🇹🇭","Drink","🍋","Fresh lime drink sweetened to taste.",40.0,"฿",true,R.drawable.food_th029),
 Food("th021","Nam tok moo","Thailand","🇹🇭","Snack","🥩","Grilled pork salad with herbs, lime and toasted rice powder.",120.0,"฿",false,R.drawable.food_th021),
 Food("th018","Pad kra pao","Thailand","🇹🇭","Main dish","🍳","Stir-fried holy basil with meat, chilli and garlic, often with fried egg.",100.0,"฿",false,R.drawable.food_th018),
 Food("th003","Pad see ew","Thailand","🇹🇭","Street food","🍜","Wide rice noodles stir-fried with dark soy, egg and greens.",90.0,"฿",true,R.drawable.food_th003),
 Food("th02","Pad Thai","Thailand","🇹🇭","Main dish","🍜","Stir-fried rice noodles with tamarind, egg and peanuts.",8.0,"฿",false,R.drawable.food_th02),
 Food("th009","Por pia tod","Thailand","🇹🇭","Street food","🥟","Crispy fried spring rolls with vegetable or meat filling.",60.0,"฿",true,R.drawable.food_th009),
 Food("th011","Roti mataba","Thailand","🇹🇭","Street food","🫓","Flaky pan-fried flatbread folded around savoury or sweet filling.",70.0,"฿",true,R.drawable.food_th011),
 Food("th006","Sai krok Isan","Thailand","🇹🇭","Street food","🌭","Fermented northeastern pork sausage, grilled and served with cabbage.",60.0,"฿",true,R.drawable.food_th006),
 Food("th033","Sato","Thailand","🇹🇭","Drink","🍶","Traditional fermented rice beverage from northeastern Thailand.",80.0,"฿",false,R.drawable.food_th033),
 Food("th031","Singha beer","Thailand","🇹🇭","Drink","🍺","Thai lager commonly found alongside street food.",90.0,"฿",false,R.drawable.food_th031),
 Food("th007","Som tam","Thailand","🇹🇭","Snack","🥗","Green papaya salad pounded with lime, chilli, fish sauce and peanuts.",70.0,"฿",true,R.drawable.food_th007),
 Food("th027","Thai iced tea","Thailand","🇹🇭","Drink","🧋","Strong sweet tea with milk, served over ice.",50.0,"฿",true,R.drawable.food_th027),
 Food("th022","Thai omelette","Thailand","🇹🇭","Street food","🍳","Fluffy deep-fried omelette served over rice.",70.0,"฿",true,R.drawable.food_th022),
 Food("th026","Thong yip","Thailand","🇹🇭","Dessert","🥚","Golden flower-shaped egg-yolk sweet in syrup.",50.0,"฿",true,R.drawable.food_th026),
 Food("th008","Tod mun pla","Thailand","🇹🇭","Snack","🍘","Thai fish cakes seasoned with curry paste and kaffir lime leaf.",90.0,"฿",true,R.drawable.food_th008),
 Food("th014","Tom kha gai","Thailand","🇹🇭","Main dish","🥥","Coconut soup with chicken, galangal and herbs.",140.0,"฿",false,R.drawable.food_th014),
 Food("th013","Tom yum goong","Thailand","🇹🇭","Main dish","🍲","Hot-sour shrimp soup with lemongrass, galangal and lime leaf.",150.0,"฿",false,R.drawable.food_th013),
 Food("th024","Tub tim grob","Thailand","🇹🇭","Dessert","🍧","Crunchy water chestnuts in coconut milk and crushed ice.",60.0,"฿",true,R.drawable.food_th024),
 Food("tr014","Acılı ezme","Türkiye","🇹🇷","Meze","🌶️","Spicy finely chopped tomato, pepper and herb relish.",90.0,"₺",true,R.drawable.food_tr014),
 Food("tr020","Adana kebap","Türkiye","🇹🇷","Main dish","🍢","Spicy minced lamb kebab grilled on a wide skewer.",300.0,"₺",false,R.drawable.food_tr020),
 Food("tr031","Ayran","Türkiye","🇹🇷","Drink","🥛","Cold salted yoghurt drink served with kebabs and pide.",50.0,"₺",true,R.drawable.food_tr031),
 Food("tr027","Baklava","Türkiye","🇹🇷","Dessert","🥮","Layered filo pastry with nuts and syrup or honey.",150.0,"₺",true,R.drawable.food_gr027),
 Food("tr005","Balık ekmek","Türkiye","🇹🇷","Street food","🥪","Grilled fish sandwich, famously sold near Istanbul waterfronts.",220.0,"₺",true,R.drawable.food_tr005),
 Food("tr017","Beyaz peynir","Türkiye","🇹🇷","Cheese","🧀","Brined white cheese served at breakfast and in meze.",150.0,"₺",false,R.drawable.food_tr017),
 Food("tr009","Börek","Türkiye","🇹🇷","Street food","🥐","Flaky pastry layered or rolled around cheese, spinach or meat.",100.0,"₺",true,R.drawable.food_tr009),
 Food("tr030","Dondurma","Türkiye","🇹🇷","Dessert","🍦","Elastic Turkish ice cream traditionally made with salep.",100.0,"₺",true,R.drawable.food_tr030),
 Food("tr02","Döner","Türkiye","🇹🇷","Street food","🥙","Seasoned meat shaved from a rotating spit.",6.0,"₺",true,R.drawable.food_tr02),
 Food("tr003","Döner kebab","Türkiye","🇹🇷","Street food","🥙","Thinly sliced meat from a vertical rotisserie in bread or wrap.",180.0,"₺",true,R.drawable.food_tr02),
 Food("tr008","Gözleme","Türkiye","🇹🇷","Street food","🫓","Thin hand-rolled flatbread filled with cheese, spinach or potato.",150.0,"₺",true,R.drawable.food_tr008),
 Food("tr013","Haydari","Türkiye","🇹🇷","Meze","🥣","Thick strained-yoghurt dip with herbs and garlic.",100.0,"₺",true,R.drawable.food_tr013),
 Food("tr019","İskender kebap","Türkiye","🇹🇷","Main dish","🥩","Bursa-style döner over bread with tomato sauce, yoghurt and butter.",350.0,"₺",false,R.drawable.food_tr019),
 Food("tr006","Kokoreç","Türkiye","🇹🇷","Street food","🥖","Seasoned grilled lamb intestines chopped and served in bread.",200.0,"₺",true,R.drawable.food_tr006),
 Food("tr010","Kumpir","Türkiye","🇹🇷","Street food","🥔","Large baked potato mashed with butter and cheese, then loaded with toppings.",180.0,"₺",true,R.drawable.food_tr010),
 Food("tr024","Kuru fasulye","Türkiye","🇹🇷","Main dish","🥘","White beans slowly stewed in tomato sauce, often with rice.",200.0,"₺",false,R.drawable.food_tr024),
 Food("tr026","Künefe","Türkiye","🇹🇷","Dessert","🧀","Crisp shredded pastry around stretchy cheese, soaked in syrup.",180.0,"₺",true,R.drawable.food_tr026),
 Food("tr004","Lahmacun","Türkiye","🇹🇷","Street food","🫓","Thin crisp flatbread topped with minced meat, herbs and spices.",120.0,"₺",true,R.drawable.food_tr004),
 Food("tr028","Lokum","Türkiye","🇹🇷","Dessert","🍬","Turkish delight, a chewy sweet often flavoured with rose or citrus.",100.0,"₺",true,R.drawable.food_tr028),
 Food("tr022","Mantı","Türkiye","🇹🇷","Main dish","🥟","Tiny dumplings topped with garlicky yoghurt and spiced butter.",280.0,"₺",false,R.drawable.food_tr022),
 Food("tr023","Menemen","Türkiye","🇹🇷","Main dish","🍳","Eggs gently scrambled with tomato, green pepper and spices.",180.0,"₺",false,R.drawable.food_tr023),
 Food("tr012","Meze tabağı","Türkiye","🇹🇷","Meze","🥗","Selection of small cold and warm dishes shared before a meal.",300.0,"₺",false,R.drawable.food_tr012),
 Food("tr007","Midye dolma","Türkiye","🇹🇷","Street food","🦪","Mussels stuffed with spiced rice, sold individually with lemon.",35.0,"₺",true,R.drawable.food_tr007),
 Food("tr016","Pastırma","Türkiye","🇹🇷","Charcuterie","🥩","Cured beef coated with a fenugreek-spice paste.",250.0,"₺",false,R.drawable.food_tr016),
 Food("tr025","Pide","Türkiye","🇹🇷","Main dish","🍕","Boat-shaped baked flatbread topped with cheese, egg or meat.",220.0,"₺",false,R.drawable.food_tr025),
 Food("tr035","Rakı","Türkiye","🇹🇷","Drink","🥃","Anise spirit traditionally diluted with water and shared with meze.",250.0,"₺",false,R.drawable.food_tr035),
 Food("tr01","Simit","Türkiye","🇹🇷","Street food","🥯","Sesame-crusted bread ring, sold by street vendors.",2.0,"₺",true,R.drawable.food_gr004),
 Food("tr015","Sucuk","Türkiye","🇹🇷","Charcuterie","🌭","Spiced, air-dried beef sausage, often grilled or cooked with eggs.",180.0,"₺",false,R.drawable.food_tr015),
 Food("tr029","Sütlaç","Türkiye","🇹🇷","Dessert","🍮","Creamy rice pudding, often baked until browned on top.",100.0,"₺",true,R.drawable.food_tr029),
 Food("tr018","Tulum peyniri","Türkiye","🇹🇷","Cheese","🧀","Tangy aged cheese traditionally matured in a skin or container.",180.0,"₺",false,R.drawable.food_tr018),
 Food("tr033","Türk kahvesi","Türkiye","🇹🇷","Drink","☕","Finely ground coffee simmered unfiltered in a small pot.",70.0,"₺",true,R.drawable.food_tr033),
 Food("tr021","Urfa kebap","Türkiye","🇹🇷","Main dish","🍢","Milder minced-meat kebab from Şanlıurfa.",300.0,"₺",false,R.drawable.food_tr021),
 Food("tr034","Çay","Türkiye","🇹🇷","Drink","🍵","Strong black tea served in small tulip-shaped glasses.",30.0,"₺",true,R.drawable.food_tr034),
 Food("tr011","Çiğ köfte","Türkiye","🇹🇷","Meze","🌶️","Spiced bulgur mixture shaped into bites, often wrapped in lettuce.",100.0,"₺",true,R.drawable.food_tr011),
 Food("tr032","Şalgam suyu","Türkiye","🇹🇷","Drink","🥤","Tangy fermented turnip-and-carrot drink, often served with kebab.",60.0,"₺",true,R.drawable.food_tr032),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TripFoodDexApp() }
    }
}

@Composable
fun TripFoodDexApp() {
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
        }.getOrDefault("?")
    }
    val prefs = remember { context.getSharedPreferences("tripfooddex", Context.MODE_PRIVATE) }
    val caught = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("caught", emptySet()) ?: emptySet()) } }
    val photos = remember { mutableStateMapOf<String, String>().apply { val j = JSONObject(prefs.getString("photos", "{}") ?: "{}"); j.keys().forEach { k -> put(k, j.optString(k)) } } }
    val paid = remember { mutableStateMapOf<String, String>().apply { val j = JSONObject(prefs.getString("paid", "{}") ?: "{}"); j.keys().forEach { k -> put(k, j.optString(k)) } } }
    val notes = remember { mutableStateMapOf<String, String>().apply { val j = JSONObject(prefs.getString("notes", "{}") ?: "{}"); j.keys().forEach { k -> put(k, j.optString(k)) } } }
    var tab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<Food?>(null) }
    var priceText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var photoTarget by remember { mutableStateOf<String?>(null) }
    var photoPath by remember { mutableStateOf<String?>(null) }

    fun savePhoto(id: String, path: String) {
        photos[id] = path
        if (id !in caught) caught.add(id)
        prefs.edit()
            .putStringSet("caught", caught.toSet())
            .putString("photos", JSONObject(photos.toMap()).toString())
            .apply()
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val id = photoTarget
        val path = photoPath
        if (ok && id != null && path != null) savePhoto(id, path)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = photoTarget
        if (uri != null && id != null) {
            val result = runCatching { savePickedImage(context, uri, id) }
            val saved = result.getOrNull()
            if (saved != null) {
                savePhoto(id, saved)
                Toast.makeText(context, "Photo added to your collection", Toast.LENGTH_SHORT).show()
            } else {
                val reason = result.exceptionOrNull()?.message?.takeIf { it.isNotBlank() }
                Toast.makeText(
                    context,
                    if (reason != null) "Could not import photo: $reason" else "Could not import photo",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val visible = foods.filter { f ->
        (tab != 1 || f.id in caught) &&
            (tab != 2 || f.id !in caught) &&
            (category == "All" || f.category == category) &&
            (search.isBlank() || f.name.contains(search, true) || f.country.contains(search, true))
    }
    val categories = listOf("All", "Street food", "Petiscos", "Tapas", "Aperitivo", "Meze", "Izakaya", "Main dish", "Dessert", "Drink", "Snack", "Charcuterie", "Cheese")

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Yellow,
            background = Navy,
            surface = Panel,
            onSurface = Color.White,
            surfaceVariant = PanelHigh,
            onSurfaceVariant = Muted
        )
    ) {
        Box(Modifier.fillMaxSize().background(Navy)) {
            Column(Modifier.fillMaxSize()) {
                Header(caught.size, versionName)
                if (tab == 0 || tab == 1 || tab == 2) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text("Search a dish or country…", color = Muted, fontSize = 15.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted, modifier = Modifier.size(22.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        colors = fieldColors()
                    )
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { category = c },
                                label = { Text(c, fontSize = 14.sp, fontWeight = if (category == c) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Panel,
                                    labelColor = Color.White,
                                    selectedContainerColor = Yellow,
                                    selectedLabelColor = Navy
                                )
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (tab == 1) "YOUR COLLECTION" else if (tab == 2) "STILL TO DISCOVER" else "GLOBAL FOOD DEX",
                                color = Yellow,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text("${visible.size} discoveries", color = Muted, fontSize = 13.sp)
                        }
                        Text("${caught.size}/${foods.size} caught", color = Mint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visible) { food ->
                            FoodCard(food, food.id in caught, photos[food.id]) {
                                selected = food
                                priceText = paid[food.id] ?: ""
                                note = notes[food.id] ?: ""
                            }
                        }
                    }
                } else {
                    StatsScreen(caught, photos, versionName)
                }
            }
            NavigationBar(Modifier.align(Alignment.BottomCenter), tab) { tab = it }
        }

        selected?.let { food ->
            AlertDialog(
                onDismissRequest = { selected = null },
                containerColor = Panel,
                title = {
                    Text("${food.flag}  ${food.name}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 25.sp)
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        food.artwork?.let {
                            Image(
                                painterResource(it),
                                contentDescription = food.name,
                                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(14.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                        Text(
                            "${food.country.uppercase()}  •  ${food.category.uppercase()}",
                            color = Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(food.desc, color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
                        if (food.sf) Text("⚡ STREET FIND  •  Try it when you spot it", color = Mint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Price ceiling: ${food.maxPrice} ${food.currency}", color = Yellow, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        OutlinedTextField(
                            priceText,
                            { priceText = it },
                            label = { Text("Price paid", fontSize = 14.sp) },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors()
                        )
                        OutlinedTextField(
                            note,
                            { note = it },
                            label = { Text("Your tasting note", fontSize = 14.sp) },
                            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors()
                        )
                        photos[food.id]?.let { p ->
                            LocalPhoto(
                                p,
                                "Your ${food.name} tasting photo",
                                Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Text("📸 Personal tasting photo saved", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val dir = File(context.filesDir, "photos").apply { mkdirs() }
                                    val f = File(dir, "${food.id}_${System.currentTimeMillis()}.jpg")
                                    photoTarget = food.id
                                    photoPath = f.absolutePath
                                    camera.launch(androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".provider", f))
                                    selected = null
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Outline)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Camera", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    photoTarget = food.id
                                    gallery.launch("image/*")
                                    selected = null
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Outline)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gallery", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (food.id !in caught) caught.add(food.id)
                            paid[food.id] = priceText
                            notes[food.id] = note
                            prefs.edit()
                                .putStringSet("caught", caught.toSet())
                                .putString("photos", JSONObject(photos.toMap()).toString())
                                .putString("paid", JSONObject(paid.toMap()).toString())
                                .putString("notes", JSONObject(notes.toMap()).toString())
                                .apply()
                            selected = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Navy)
                    ) {
                        Text("CAUGHT!", fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selected = null }) {
                        Text("CLOSE", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun LocalPhoto(path: String, description: String, modifier: Modifier = Modifier) {
    val bitmap = remember(path) { runCatching { decodeSampledBitmap(path)?.asImageBitmap() }.getOrNull() }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = description, modifier = modifier, contentScale = androidx.compose.ui.layout.ContentScale.Crop)
    } else {
        Box(modifier.background(PanelHigh), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.BrokenImage, contentDescription = "Photo unavailable", tint = Muted, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun Header(count: Int, versionName: String) {
    Row(
        Modifier.fillMaxWidth().background(TopBar).statusBarsPadding().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painterResource(R.drawable.tripfooddex_carnet_explorer),
            contentDescription = "TripFoodDex Carnet Explorer",
            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("TRIPFOODDEX", fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.2.sp, color = Color.White)
            Text("Your food discovery journal • v$versionName", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("DEX LV. ${1 + count / 5}", color = Yellow, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Text("$count captured", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FoodCard(f: Food, caught: Boolean, photo: String?, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .clickable(onClick = onClick)
            .border(1.2.dp, if (caught) Mint.copy(alpha = 0.7f) else Outline.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
    ) {
        Box(
            Modifier.fillMaxWidth().height(128.dp).background(Brush.linearGradient(listOf(PanelHigh, Color(0xFF223044)))),
            contentAlignment = Alignment.Center
        ) {
            when {
                photo != null -> LocalPhoto(photo, f.name, Modifier.fillMaxSize())
                f.artwork != null -> Image(
                    painterResource(f.artwork),
                    contentDescription = f.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                else -> Text(f.emoji, fontSize = 56.sp)
            }
            Text(f.flag, Modifier.align(Alignment.TopStart).padding(10.dp), fontSize = 20.sp)
            if (caught) {
                Box(Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(Mint).padding(5.dp)) {
                    Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = Navy)
                }
            }
            if (f.sf) {
                Box(Modifier.align(Alignment.BottomStart).padding(8.dp).clip(RoundedCornerShape(6.dp)).background(Yellow).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("SF", color = Navy, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                f.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(f.country, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("≤ ${f.maxPrice}${f.currency}", color = Yellow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    if (caught) "CAUGHT" else "DISCOVER",
                    color = if (caught) Mint else Muted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun NavigationBar(modifier: Modifier, tab: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier.fillMaxWidth().background(TopBar).navigationBarsPadding().padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            Triple(Icons.Default.Explore, "Explore", 0),
            Triple(Icons.Default.CollectionsBookmark, "My Dex", 1),
            Triple(Icons.Default.Radar, "To find", 2),
            Triple(Icons.Default.BarChart, "Stats", 3)
        ).forEach { (ic, label, index) ->
            val active = tab == index
            Column(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) PanelHigh else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(ic, null, tint = if (active) Yellow else Muted, modifier = Modifier.size(25.dp))
                Spacer(Modifier.height(3.dp))
                Text(
                    label,
                    color = if (active) Yellow else Muted,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StatsScreen(caught: List<String>, photos: Map<String, String>, versionName: String) {
    val countries = foods.map { it.country }.distinct().sorted()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 130.dp)
    ) {
        Text("TRAINER PROFILE", color = Yellow, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text("Your taste adventure", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("CAPTURED", "${caught.size}", Modifier.weight(1f))
            StatBox("COUNTRIES", "${foods.filter { it.id in caught }.map { it.country }.distinct().size}", Modifier.weight(1f))
            StatBox("REMAINING", "${foods.size - caught.size}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        Text("COUNTRY PROGRESS", fontWeight = FontWeight.Bold, color = Yellow, fontSize = 14.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        countries.forEach { c ->
            val list = foods.filter { it.country == c }
            val n = list.count { it.id in caught }
            Column(Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${list.first().flag}  $c", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Text("$n/${list.size}", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { n.toFloat() / list.size },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).clip(CircleShape),
                    color = Mint,
                    trackColor = PanelHigh
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("A good trip leaves crumbs and memories.", color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            "TripFoodDex v$versionName • ${foods.size} specialties • Photos: Wikimedia Commons contributors (credits bundled in app)",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Panel)
            .border(1.dp, Outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(label, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, color = Yellow, fontSize = 28.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Yellow,
    unfocusedBorderColor = Outline,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = Yellow,
    unfocusedLabelColor = Muted,
    cursorColor = Yellow,
    focusedPlaceholderColor = Muted,
    unfocusedPlaceholderColor = Muted
)

private fun decodeSampledBitmap(path: String, maxDim: Int = 1200): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    val largest = maxOf(bounds.outWidth, bounds.outHeight)
    while (largest / sample > maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(path, opts)
}

private fun savePickedImage(context: Context, uri: Uri, id: String): String {
    val dir = File(context.filesDir, "photos").apply { mkdirs() }
    val out = File(dir, "${id}_${System.currentTimeMillis()}.jpg")
    val bitmap = decodeImageForImport(context, uri)
        ?: throw IllegalStateException("Unsupported or unreadable image")
    try {
        out.outputStream().use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, stream)) {
                throw IllegalStateException("Compression failed")
            }
        }
    } catch (e: Exception) {
        out.delete()
        throw e
    } finally {
        bitmap.recycle()
    }
    return out.absolutePath
}

private fun decodeImageForImport(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(resolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val largest = maxOf(width, height)
            if (largest > 1600) {
                val scale = 1600f / largest
                decoder.setTargetSize(
                    (width * scale).coerceAtLeast(1f).toInt(),
                    (height * scale).coerceAtLeast(1f).toInt()
                )
            }
            decoder.isMutableRequired = false
        }
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    val largest = maxOf(bounds.outWidth, bounds.outHeight)
    while (largest / sample > 1600) sample *= 2
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return null
    val rotated = rotateByExif(context, uri, decoded)
    if (rotated !== decoded) decoded.recycle()
    return rotated
}

private fun rotateByExif(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
    val orientation = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postRotate(90f); matrix.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postRotate(270f); matrix.postScale(-1f, 1f) }
        else -> return bitmap
    }
    return runCatching { Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true) }.getOrDefault(bitmap)
}
