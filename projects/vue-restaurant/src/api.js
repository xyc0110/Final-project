import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080', 
  headers: {
    'Content-Type': 'application/json'
  }
});

export default {
  getUsers() {
    return apiClient.get('/users');
  },
  deleteUser(id) {
    return apiClient.delete(`/users/${id}`);
  },
  addUser(user) {
    return apiClient.post('/users', user);
  }
}
