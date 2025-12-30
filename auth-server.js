const express = require('express');
const cors = require('cors');
const app = express();

app.use(cors({
  origin: 'http://localhost:3000',
  credentials: true
}));
app.use(express.json());

app.post('/api/auth/signup', (req, res) => {
  res.json({
    token: 'mock-token-' + Date.now(),
    email: req.body.email,
    firstName: req.body.firstName,
    lastName: req.body.lastName,
    role: req.body.role,
    userId: 1
  });
});

app.post('/api/auth/login', (req, res) => {
  res.json({
    token: 'mock-token-' + Date.now(),
    email: req.body.email,
    firstName: 'Test',
    lastName: 'User',
    role: 'PARENT',
    userId: 1
  });
});

app.get('/api/users/children', (req, res) => {
  res.json([
    {id: 1, firstName: 'Emma', lastName: 'Johnson', age: 8, neurodivergences: ['ADHD']},
    {id: 2, firstName: 'Alex', lastName: 'Smith', age: 10, neurodivergences: ['AUTISM']}
  ]);
});

app.post('/api/users/children', (req, res) => {
  res.json({...req.body, id: Date.now()});
});

app.listen(8080, () => console.log('Auth service running on port 8080'));