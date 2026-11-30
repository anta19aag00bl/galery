package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.SheikahEyeEmblem
import com.example.ui.components.SheikahSlateBackground
import com.example.ui.screens.AlbumCollectionType
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.PhotoViewerScreen
import com.example.ui.screens.PhotosScreen
import com.example.ui.theme.SheikahBorder
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahCyanContainer
import com.example.ui.theme.SheikahGalleryTheme
import com.example.ui.theme.SheikahSurface
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary
import com.example.ui.viewmodel.GalleryEvent
import com.example.ui.viewmodel.GalleryViewModel

private object GalleryRoutes {
    const val PHOTOS = "photos"
    const val ALBUMS = "albums"
    const val FAVORITES = "favorites"
    const val TRASH = "trash"
    const val ALBUM_DETAIL = "album/{albumId}"
    const val VIEWER = "viewer/{photoId}?source={source}&albumId={albumId}"

    fun albumDetail(albumId: Long) = "album/$albumId"
    fun viewer(photoId: Long, source: String, albumId: Long = -1L) =
        "viewer/$photoId?source=$source&albumId=$albumId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SheikahGalleryTheme {
                SheikahGalleryApp()
            }
        }
    }
}

@Composable
fun SheikahGalleryApp(
    viewModel: GalleryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: GalleryRoutes.PHOTOS
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingTargetAlbumId by remember { mutableStateOf<Long?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 25)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importFromPicker(uris, pendingTargetAlbumId)
        }
        pendingTargetAlbumId = null
    }

    fun launchPhotoPicker(targetAlbumId: Long? = null) {
        pendingTargetAlbumId = targetAlbumId
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GalleryEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is GalleryEvent.LaunchShare -> context.startActivity(event.intent)
            }
        }
    }

    BackHandler(enabled = state.isSelectionMode) {
        viewModel.clearSelection()
    }

    val isTopLevelRoute = currentRoute == GalleryRoutes.PHOTOS || currentRoute == GalleryRoutes.ALBUMS
    val isViewerRoute = currentRoute.startsWith("viewer/")

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val adaptiveColumnsOffset = when {
            maxWidth >= 900.dp -> 2
            maxWidth >= 600.dp -> 1
            else -> 0
        }

        SheikahSlateBackground {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = if (isViewerRoute) WindowInsets(0) else WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopLevelRoute && !isWideScreen && !state.isSelectionMode) {
                        NavigationBar(
                            containerColor = SheikahSurface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == GalleryRoutes.PHOTOS,
                                onClick = {
                                    if (currentRoute != GalleryRoutes.PHOTOS) {
                                        navController.navigate(GalleryRoutes.PHOTOS) {
                                            popUpTo(GalleryRoutes.PHOTOS) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == GalleryRoutes.PHOTOS) Icons.Filled.Photo else Icons.Outlined.Photo,
                                        contentDescription = "Fotos"
                                    )
                                },
                                label = { Text("Fotos") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SheikahCyan,
                                    selectedTextColor = SheikahCyan,
                                    indicatorColor = SheikahCyanContainer,
                                    unselectedIconColor = SheikahTextSecondary,
                                    unselectedTextColor = SheikahTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_photos_tab")
                            )
                            NavigationBarItem(
                                selected = currentRoute == GalleryRoutes.ALBUMS,
                                onClick = {
                                    if (currentRoute != GalleryRoutes.ALBUMS) {
                                        navController.navigate(GalleryRoutes.ALBUMS) {
                                            popUpTo(GalleryRoutes.PHOTOS) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == GalleryRoutes.ALBUMS) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary,
                                        contentDescription = "Álbumes"
                                    )
                                },
                                label = { Text("Álbumes") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SheikahCyan,
                                    selectedTextColor = SheikahCyan,
                                    indicatorColor = SheikahCyanContainer,
                                    unselectedIconColor = SheikahTextSecondary,
                                    unselectedTextColor = SheikahTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_albums_tab")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevelRoute && isWideScreen && !state.isSelectionMode) {
                        NavigationRail(
                            containerColor = SheikahSurface.copy(alpha = 0.94f),
                            header = {
                                Box(modifier = Modifier.padding(vertical = 12.dp)) {
                                    SheikahEyeEmblem(size = 28.dp, tint = SheikahCyan)
                                }
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavigationRailItem(
                                selected = currentRoute == GalleryRoutes.PHOTOS,
                                onClick = {
                                    navController.navigate(GalleryRoutes.PHOTOS) {
                                        popUpTo(GalleryRoutes.PHOTOS) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == GalleryRoutes.PHOTOS) Icons.Filled.Photo else Icons.Outlined.Photo,
                                        contentDescription = "Fotos"
                                    )
                                },
                                label = { Text("Fotos") },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SheikahCyan,
                                    selectedTextColor = SheikahCyan,
                                    indicatorColor = SheikahCyanContainer,
                                    unselectedIconColor = SheikahTextSecondary,
                                    unselectedTextColor = SheikahTextSecondary
                                )
                            )
                            NavigationRailItem(
                                selected = currentRoute == GalleryRoutes.ALBUMS,
                                onClick = {
                                    navController.navigate(GalleryRoutes.ALBUMS) {
                                        popUpTo(GalleryRoutes.PHOTOS) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == GalleryRoutes.ALBUMS) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary,
                                        contentDescription = "Álbumes"
                                    )
                                },
                                label = { Text("Álbumes") },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SheikahCyan,
                                    selectedTextColor = SheikahCyan,
                                    indicatorColor = SheikahCyanContainer,
                                    unselectedIconColor = SheikahTextSecondary,
                                    unselectedTextColor = SheikahTextSecondary
                                )
                            )
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = GalleryRoutes.PHOTOS,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(GalleryRoutes.PHOTOS) {
                            PhotosScreen(
                                state = state,
                                adaptiveColumnsOffset = adaptiveColumnsOffset,
                                onOpenPhoto = { photo ->
                                    navController.navigate(GalleryRoutes.viewer(photo.id, "all"))
                                },
                                onToggleSelection = viewModel::toggleSelection,
                                onSelectAll = { viewModel.selectAll(state.filteredPhotos) },
                                onClearSelection = viewModel::clearSelection,
                                onSetCategory = viewModel::setCategoryFilter,
                                onSetSearchActive = viewModel::setSearchActive,
                                onSetSearchQuery = viewModel::setSearchQuery,
                                onToggleGridDensity = viewModel::toggleGridDensity,
                                onImportPhotosClick = { launchPhotoPicker(null) },
                                onShareSelected = { viewModel.shareSelected(state.filteredPhotos) },
                                onFavoriteSelected = viewModel::favoriteSelected,
                                onMoveSelectedToAlbum = viewModel::moveSelectedToAlbum,
                                onCreateAlbum = viewModel::createAlbum,
                                onTrashSelected = viewModel::trashSelected
                            )
                        }

                        composable(GalleryRoutes.ALBUMS) {
                            AlbumsScreen(
                                state = state,
                                adaptiveColumnsOffset = adaptiveColumnsOffset,
                                onOpenAlbum = { albumId ->
                                    viewModel.clearSelection()
                                    navController.navigate(GalleryRoutes.albumDetail(albumId))
                                },
                                onOpenFavorites = {
                                    viewModel.clearSelection()
                                    navController.navigate(GalleryRoutes.FAVORITES)
                                },
                                onOpenTrash = {
                                    viewModel.clearSelection()
                                    navController.navigate(GalleryRoutes.TRASH)
                                },
                                onCreateAlbum = viewModel::createAlbum,
                                onRenameAlbum = viewModel::renameAlbum,
                                onDeleteCustomAlbum = viewModel::deleteCustomAlbum
                            )
                        }

                        composable(
                            route = GalleryRoutes.ALBUM_DETAIL,
                            arguments = listOf(navArgument("albumId") { type = NavType.LongType })
                        ) { entry ->
                            val albumId = entry.arguments?.getLong("albumId") ?: 1L
                            val album = state.albums.firstOrNull { it.id == albumId }
                            val albumPhotos by viewModel.observeAlbumPhotos(albumId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())

                            AlbumDetailScreen(
                                title = album?.name ?: "Álbum",
                                subtitle = album?.subtitle ?: "",
                                collectionType = AlbumCollectionType.ALBUM,
                                photos = albumPhotos,
                                allAlbums = state.albums,
                                selectedPhotoIds = state.selectedPhotoIds,
                                gridColumns = (state.gridColumns + adaptiveColumnsOffset).coerceIn(3, 6),
                                onBack = {
                                    viewModel.clearSelection()
                                    navController.popBackStack()
                                },
                                onOpenPhoto = { photo ->
                                    navController.navigate(GalleryRoutes.viewer(photo.id, "album", albumId))
                                },
                                onToggleSelection = viewModel::toggleSelection,
                                onSelectAll = { viewModel.selectAll(albumPhotos) },
                                onClearSelection = viewModel::clearSelection,
                                onImportHere = { launchPhotoPicker(albumId) },
                                onShareSelected = { viewModel.shareSelected(albumPhotos) },
                                onFavoriteSelected = { viewModel.favoriteSelected(true) },
                                onMoveSelectedToAlbum = viewModel::moveSelectedToAlbum,
                                onCreateAlbum = viewModel::createAlbum,
                                onTrashSelected = viewModel::trashSelected,
                                onRestoreSelected = {},
                                onDeletePermanentlySelected = {},
                                onEmptyTrash = {}
                            )
                        }

                        composable(GalleryRoutes.FAVORITES) {
                            AlbumDetailScreen(
                                title = "Favoritas",
                                subtitle = "Capturas destacadas",
                                collectionType = AlbumCollectionType.FAVORITES,
                                photos = state.favoritePhotos,
                                allAlbums = state.albums,
                                selectedPhotoIds = state.selectedPhotoIds,
                                gridColumns = (state.gridColumns + adaptiveColumnsOffset).coerceIn(3, 6),
                                onBack = {
                                    viewModel.clearSelection()
                                    navController.popBackStack()
                                },
                                onOpenPhoto = { photo ->
                                    navController.navigate(GalleryRoutes.viewer(photo.id, "favorites"))
                                },
                                onToggleSelection = viewModel::toggleSelection,
                                onSelectAll = { viewModel.selectAll(state.favoritePhotos) },
                                onClearSelection = viewModel::clearSelection,
                                onImportHere = null,
                                onShareSelected = { viewModel.shareSelected(state.favoritePhotos) },
                                onFavoriteSelected = { viewModel.favoriteSelected(false) },
                                onMoveSelectedToAlbum = viewModel::moveSelectedToAlbum,
                                onCreateAlbum = viewModel::createAlbum,
                                onTrashSelected = viewModel::trashSelected,
                                onRestoreSelected = {},
                                onDeletePermanentlySelected = {},
                                onEmptyTrash = {}
                            )
                        }

                        composable(GalleryRoutes.TRASH) {
                            AlbumDetailScreen(
                                title = "Papelera",
                                subtitle = "Elementos eliminados",
                                collectionType = AlbumCollectionType.TRASH,
                                photos = state.trashedPhotos,
                                allAlbums = state.albums,
                                selectedPhotoIds = state.selectedPhotoIds,
                                gridColumns = (state.gridColumns + adaptiveColumnsOffset).coerceIn(3, 6),
                                onBack = {
                                    viewModel.clearSelection()
                                    navController.popBackStack()
                                },
                                onOpenPhoto = { photo ->
                                    navController.navigate(GalleryRoutes.viewer(photo.id, "trash"))
                                },
                                onToggleSelection = viewModel::toggleSelection,
                                onSelectAll = { viewModel.selectAll(state.trashedPhotos) },
                                onClearSelection = viewModel::clearSelection,
                                onImportHere = null,
                                onShareSelected = {},
                                onFavoriteSelected = {},
                                onMoveSelectedToAlbum = { _, _ -> },
                                onCreateAlbum = viewModel::createAlbum,
                                onTrashSelected = {},
                                onRestoreSelected = {
                                    viewModel.restorePhotos(state.selectedPhotoIds.toList())
                                },
                                onDeletePermanentlySelected = {
                                    val targets = state.trashedPhotos.filter { it.id in state.selectedPhotoIds }
                                    viewModel.deletePermanently(targets)
                                },
                                onEmptyTrash = viewModel::emptyTrash
                            )
                        }

                        composable(
                            route = GalleryRoutes.VIEWER,
                            arguments = listOf(
                                navArgument("photoId") { type = NavType.LongType },
                                navArgument("source") {
                                    type = NavType.StringType
                                    defaultValue = "all"
                                },
                                navArgument("albumId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                }
                            )
                        ) { entry ->
                            val photoId = entry.arguments?.getLong("photoId") ?: 0L
                            val source = entry.arguments?.getString("source") ?: "all"
                            val albumId = entry.arguments?.getLong("albumId") ?: -1L

                            val albumPhotos by if (source == "album" && albumId > 0L) {
                                viewModel.observeAlbumPhotos(albumId)
                                    .collectAsStateWithLifecycle(initialValue = emptyList())
                            } else {
                                remember { mutableStateOf(emptyList()) }
                            }

                            val viewerPhotos = when (source) {
                                "favorites" -> state.favoritePhotos
                                "trash" -> state.trashedPhotos
                                "album" -> albumPhotos
                                else -> state.filteredPhotos
                            }

                            PhotoViewerScreen(
                                photos = viewerPhotos,
                                initialPhotoId = photoId,
                                albums = state.albums,
                                isTrashView = source == "trash",
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onShare = { photo -> viewModel.sharePhotos(listOf(photo)) },
                                onUpdateFilterMode = viewModel::updateFilterMode,
                                onRotate90 = viewModel::rotatePhoto90,
                                onMoveToAlbum = viewModel::moveSinglePhotoToAlbum,
                                onCreateAlbum = viewModel::createAlbum,
                                onTrashPhoto = viewModel::trashPhoto,
                                onRestorePhoto = { id -> viewModel.restorePhotos(listOf(id)) },
                                onDeleteForever = { photo -> viewModel.deletePermanently(listOf(photo)) },
                                onUpdateMetadata = viewModel::updatePhotoMetadata
                            )
                        }
                    }
                }
            }
        }
    }
}
