const express = require('express');
const app = express();

app.use(express.json());

// Simple in-memory user store
const users = [
  { id: 1, email: 'parent@test.com', password: 'password', role: 'PARENT' },
  { id: 2, email: 'teacher@test.com', password: 'password', role: 'TEACHER' }
];

// Login endpoint
app.post('/api/auth/login', (req, res) => {
  const { email, password } = req.body;
  const user = users.find(u => u.email === email && u.password === password);
  
  if (user) {
    res.json({
      token: 'fake-jwt-token',
      user: { id: user.id, email: user.email, role: user.role }
    });
  } else {
    res.status(401).json({ message: 'Invalid credentials' });
  }
});

// Register endpoint
app.post('/api/auth/register', (req, res) => {
  const { email, password, role = 'PARENT' } = req.body;
  const newUser = { id: users.length + 1, email, password, role };
  users.push(newUser);
  
  res.json({
    token: 'fake-jwt-token',
    user: { id: newUser.id, email: newUser.email, role: newUser.role }
  });
});

app.listen(8081, () => {
  console.log('Simple auth service running on port 8081');
});