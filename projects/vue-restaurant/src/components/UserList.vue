<template>
  <div>
    <h2>user list</h2>
    <ul>
      <li v-for="user in users" :key="user.id">
        {{ user.name }} - {{ user.email }}
      </li>
    </ul>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      users: []
    }
  },
  created() {
    api.getUsers().then(res => {
      this.users = res.data
    }).catch(err => {
      console.error('Failed to fetch users', err);
    })
  }
}
</script>
