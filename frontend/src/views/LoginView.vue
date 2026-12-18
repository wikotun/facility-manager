<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { ApiError } from '../api/client'

const auth = useAuthStore()
const email = ref('tech@skyzone-owingsmills.test')
const password = ref('skyzone123')
const error = ref<string | null>(null)
const submitting = ref(false)

async function handleSubmit() {
  if (!email.value || !password.value) {
    error.value = 'Enter an email and password first'
    return
  }
  error.value = null
  submitting.value = true
  try {
    await auth.login(email.value, password.value)
  } catch (err) {
    error.value = err instanceof ApiError ? err.message : 'Could not sign in'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="login-wrap">
    <form class="login-card" @submit.prevent="handleSubmit">
      <h2 style="margin-top: 0">Sky Zone maintenance</h2>
      <div class="form-row">
        <label for="email">Email</label>
        <input id="email" v-model="email" />
      </div>
      <div class="form-row">
        <label for="password">Password</label>
        <input id="password" type="password" v-model="password" />
      </div>
      <p v-if="error" class="error-text">{{ error }}</p>
      <button class="btn" type="submit" :disabled="submitting" style="width: 100%">
        {{ submitting ? 'Signing in...' : 'Sign in' }}
      </button>
      <p style="font-size: 12px; color: var(--sz-text-muted); margin-bottom: 0">
        Seeded accounts: tech@skyzone-owingsmills.test / leadership@skyzone-owingsmills.test,
        password skyzone123
      </p>
    </form>
  </div>
</template>
