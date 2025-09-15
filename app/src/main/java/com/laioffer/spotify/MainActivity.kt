package com.laioffer.spotify

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
//import androidx.media3.common.util.SystemClock
import android.os.SystemClock
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import coil.compose.AsyncImage
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.laioffer.spotify.database.DatabaseDao
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.network.NetworkApi
import com.laioffer.spotify.player.PlayerBar
import com.laioffer.spotify.player.PlayerViewModel
import com.laioffer.spotify.ui.theme.SpotifyTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

// customized extend AppCompatActivity
@AndroidEntryPoint
class MainActivity : AppCompatActivity() { // 继承自 AppCompatActivity
    // 依赖注入组件
    @Inject
    lateinit var api: NetworkApi
    @Inject
    lateinit var databaseDao: DatabaseDao

    private val playerViewModel: PlayerViewModel by viewModels() // 在 MainActivity 里定义全局播放器 ViewModel
    private val TAG = "lifecycle"
    private var startTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 记录应用启动的开始时间
        startTime = SystemClock.elapsedRealtime()
        Log.d(TAG, "App started at: $startTime")

        Log.d(TAG, "We are at onCreate")

        // 界面布局设置
        // 加载 XML 布局，设置主界面的视图
        setContentView(R.layout.activity_main) //xml实现

        // 1. BottomNavigationView 定义了底部菜单项（比如 Home、Search、Library）。
        val navView = findViewById<BottomNavigationView>(R.id.nav_view)

        // 2. NavHostFragment 是一个特殊的 Fragment，它里面会动态加载不同的子 Fragment。
        // supportFragmentManager 是 Activity 内置的 Fragment 管理器（FragmentManager 的兼容版本）。
        // 如果你用的是 FragmentActivity 或 AppCompatActivity，用 supportFragmentManager；如果是普通 Activity（很少用）就有 fragmentManager。
        // R 是 Android 自动生成的资源类，里面包含所有 id、layout、string 等资源引用。
        // R.id.xxx 就是用来唯一标识某个 View 或 Fragment 的 id。
        // findFragmentById 返回的是 Fragment 类型，要转换一下
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        // 3. 使用 NavController 来控制不同页面之间的导航。
        // 通过 navController.setGraph() 绑定一个导航图（nav_graph.xml），这个图定义了有哪些页面（destination）、页面之间的跳转关系（action），相当于“路由表”。
        // 当底部菜单项被点击时，NavigationUI.onNavDestinationSelected(it, navController) 会处理导航到目标页面。
        val navController = navHostFragment.navController
        navController.setGraph(R.navigation.nav_graph)

        // 4. NavigationUI.setupWithNavController() 会自动把菜单项和导航图里的页面绑定起来：
        // 点击某个菜单项 → 触发 NavController → 加载对应 Fragment。
        NavigationUI.setupWithNavController(navView, navController)

        // https://stackoverflow.com/questions/70703505/navigationui-not-working-correctly-with-bottom-navigation-view-implementation
        // 5. 自定义点击逻辑避免堆栈问题
        navView.setOnItemSelectedListener {  // 给 BottomNavigationView 设置点击监听器。
            NavigationUI.onNavDestinationSelected(it, navController) // 把点击的菜单项映射到 NavController 的导航操作。会执行NavController.navigate(homeFragment) 或者 NavController.navigate(favoriteFragment)，推入栈
            navController.popBackStack(it.itemId, inclusive = false)
            true
        }
        // it.itemId → 目标 Fragment 的 id（你点击的 BottomNavigationView 菜单项对应的 Fragment）
        // inclusive = false → 弹出 目标 Fragment 之前的 Fragment，保留目标 Fragment 本身
        // 效果：如果你重复点击“首页”，不会在返回栈里再生成一个新的 homeFragment，而是直接复用原来的。
        // 就是比如点了五次首页，栈里现在是12345，用了这个popBackStack之后，会把1234全弹走，只留下5

        // 全局播放器集成：在 MainActivity 中创建全局播放器
        // 这样确保播放器在整个应用生命周期内保持活跃
        val playerBar = findViewById<ComposeView>(R.id.player_bar)
        playerBar.apply {
            setContent { // setContent { ... } 就是 往这个 ComposeView 里面放 Compose 界面，虽然 MainActivity 的布局是传统 XML，但这一块 player_bar 区域会用 Compose 渲染
                MaterialTheme(colors = darkColors()) {
                    // 将全局 PlayerViewModel 传递给播放器组件
                    // 所有子 Fragment 都可以通过 activityViewModels() 访问同一个实例
                    PlayerBar(
                        playerViewModel // 传进去的 playerViewModel 是在 MainActivity 中持有的全局播放器 ViewModel。
                    )
                }
            }
        }

        // 测试代码
//        // 网络请求测试
//        GlobalScope.launch(Dispatchers.IO) {
////            val retrofit = NetworkModule.provideRetrofit()
////            val api = retrofit.create(NetworkApi::class.java)
//
//            val response = api.getHomeFeed().execute().body()
//            Log.d("Network", response.toString())
//        }
//
//        // 数据库操作测试
//        GlobalScope.launch {
//            withContext(Dispatchers.IO) {
//                val album = Album(
//                    id = 1,
//                    name =  "Hexagonal",
//                    year = "2008",
//                    cover = "https://upload.wikimedia.org/wikipedia/en/6/6d/Leessang-Hexagonal_%28cover%29.jpg",
//                    artists = "Lesssang",
//                    description = "Leessang (Korean: 리쌍) was a South Korean hip hop duo, composed of Kang Hee-gun (Gary or Garie) and Gil Seong-joon (Gil)"
//                )
//                databaseDao.favoriteAlbum(album)
//            }
//        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "We are at onStart()")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "We are at onResume()")

        // 记录应用进入 onResume() 的时间点
        val endTime = SystemClock.elapsedRealtime()
        Log.d(TAG, "App resumed at: $endTime")

        // 计算冷启动时间
        val coldStartTime = endTime - startTime
        Log.d(TAG, "Cold start time: $coldStartTime ms")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "We are at onPause()")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "We are at onStop()")
    }

    override fun onDestroy() {
        Log.d(TAG, "We are at onDestroy()")
        super.onDestroy()
    }
}

// 下面所有都只是练习用，可以删掉
@Composable
fun ArtistCardBox() {
    Box {
        Text("Alfred Sisley")
        Text("3 minutes ago")
    }
}

@Composable
fun ArtistCardColumn() {
    Column {
        Text("Alfred Sisley")
        Text("3 minutes ago")
    }
}

@Composable
fun ArtistCardRow() {
    Row {
        Text("Alfred Sisley")
        Text("3 minutes ago")
    }
}

@Composable
private fun Greeting(name: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color.Red)
    ) {
        Text(text = "Hello,")
        Text(text = name)
    }
}

@Preview
@Composable
fun PreviewArtistCardBox() {
    SpotifyTheme {
        Surface {
            ArtistCardBox()
        }
    }
}

@Preview
@Composable
fun PreviewArtistCardColumn() {
    SpotifyTheme {
        Surface {
            ArtistCardColumn()
        }
    }
}

@Preview
@Composable
fun PreviewArtistCardRow() {
    SpotifyTheme {
        Surface {
            ArtistCardRow()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    SpotifyTheme {
        Surface {
            Greeting("Laioffer123")
        }
    }
}

@Composable
private fun HelloContent(name: String, onNameChange: (String) -> Unit) { // UI
    // state
//    var name: String = MutableState("")
//    var name by remember { mutableStateOf("") }
    // side-effect

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Hello!",
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.body2
        )
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Name") }
        )
    }
}

// 123456789
// 123-(456)-789

@Composable
private fun AlbumCover() {
    Column {
        Box(modifier = Modifier.size(160.dp)) {
            AsyncImage(
                model = "https://upload.wikimedia.org/wikipedia/en/d/d1/Stillfantasy.jpg",
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            Text(
                text = "Still Fantacy",
                color = Color.White,
                modifier = Modifier
                    .padding(start = 4.dp, bottom = 8.dp)
                    .align(Alignment.BottomStart)
            )
        }
        Text(
            text = "Jay Chou",
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            style = MaterialTheme.typography.body2.copy(fontWeight = FontWeight.Bold),
            color = Color.LightGray
        )
    }
}

@Preview
@Composable
fun PreviewAlbumCover() {
    SpotifyTheme {
        AlbumCover()
    }
}

// React: TextField