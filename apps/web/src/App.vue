<script setup lang="ts">
import { onMounted } from 'vue'
import { useAuthStore } from './stores/auth'
import LoginView from './views/LoginView.vue'

const auth = useAuthStore()
onMounted(() => auth.init())
</script>

<template>
  <div v-if="auth.loading" />
  <LoginView v-else-if="!auth.user" />
  <div v-else class="app-shell">
    <header class="topbar">
      <h1>Sky Zone Owings Mills &middot; Maintenance</h1>
      <span class="user-chip">
        {{ auth.user.name }} ({{ auth.user.role }}) &middot;
        <a href="#" @click.prevent="auth.logout()" style="color: white">Sign out</a>
      </span>
    </header>
    <nav class="nav">
      <router-link to="/">Dashboard</router-link>
      <router-link to="/work-orders">Work log</router-link>
      <router-link to="/walkthroughs">Daily walkthrough</router-link>
      <router-link to="/pm-schedule">PM schedule</router-link>
    </nav>
    <main>
      <router-view />
    </main>
  </div>
</template>
