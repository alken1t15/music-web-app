import { createWebHistory, createRouter } from "vue-router";
import HomeWelcome from "../components/HomeWelcome.vue";
import RegisterPage from "../pages/RegisterPage.vue";
import LoginPage from "../pages/LoginPage.vue";
import AuthPageRouterLayout from "../layouts/AuthPageRouterLayout.vue";
import HomePage from "../pages/HomePage.vue";
import CollectionLayout from "../layouts/CollectionLayout.vue";
import UserProfile from "../components/UserProfile.vue";
import PageNotFound from "../components/PageNotFound.vue";
import PlaylistItem from "../components/PlaylistItem.vue";
import { useAuthStore } from "../stores/AuthStore";
import UploadTrack from "../components/UploadTrack.vue";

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
        component: CollectionLayout,
        meta: {
          requiresAuth: true,
        },
      },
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
  const authStore = useAuthStore();

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next({ name: "login" });
  } else next();
});

export default router;
