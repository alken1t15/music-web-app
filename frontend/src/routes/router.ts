import { createWebHistory, createRouter } from "vue-router";
import HomeWelcome from "../components/HomeWelcome.vue";
import RegisterPage from "../pages/RegisterPage.vue";
import LoginPage from "../pages/LoginPage.vue";
import AuthPageRouterLayout from "../layouts/AuthPageRouterLayout.vue";
import HomePage from "../pages/HomePage.vue";
import CollectionPlaylists from "../components/CollectionPlaylists.vue";
import UserProfile from "../components/UserProfile.vue";
import PageNotFound from "../components/PageNotFound.vue";
import PlaylistItem from "../components/PlaylistItem.vue";
import { useAuth } from "../composables/useAuth";
import UploadTrack from "../components/UploadTrack.vue";
import AllPlaylists from "../components/AllPlaylists.vue";
import LikedTracks from "../components/LikedTracks.vue";
import Test from "../components/Test.vue";

const routes = [
  {
    path: "/",
    component: HomePage,
    children: [
      {
        path: "/",
        component: HomeWelcome,
        meta: {
          requiresAuth: true,
        },
      },
      {
        path: "/collection",
        component: CollectionPlaylists,
        meta: {
          requiresAuth: true,
        },
      },
      {
        path: "/collection/playlists",
        component: AllPlaylists,
        meta: {
          requiresAuth: true,
        },
      },
      { path: "/collection/likes", component: LikedTracks, meta: { requiresAuth: true } },
      { path: "/search", component: () => import("../components/CatalogSearch.vue"), meta: { requiresAuth: true } },
      { path: "/collection/uploads", component: () => import("../components/MyUploads.vue"), meta: { requiresAuth: true } },
      { path: "/history", component: () => import("../components/ListeningHistory.vue"), meta: { requiresAuth: true } },
      {
        path: "/upload-track",
        component: UploadTrack,
        meta: {
          requiresAuth: true,
        },
      },
      {
        path: "/playlists/:playlistId",
        component: PlaylistItem,
        name: "playlist",
        meta: {
          requiresAuth: true,
        },
      },
      {
        path: "/user/:userId",
        component: UserProfile,
        name: "user",
        meta: { requiresAuth: true },
      },
      {
        path: "/test",
        component: Test,
        meta: { requiresAuth: true },
      },
      {
        path: "/:pathMatch(.*)",
        component: PageNotFound,
        meta: { requiresAuth: true },
      },
    ],
  },
  {
    path: "/auth",
    component: AuthPageRouterLayout,
    children: [
      { path: "login", name: "login", component: LoginPage },
      { path: "register", name: "register", component: RegisterPage },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  const { isAuthenticated } = useAuth();

  if (
    (to.name === "login" || to.name === "register") &&
    isAuthenticated.value
  ) {
    next({ path: "/" });
    return;
  }

  if (to.meta.requiresAuth && !isAuthenticated.value) {
    next({ name: "login" });
  } else next();
});

export default router;
