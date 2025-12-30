const express = require('express');
const cors = require('cors');
const app = express();

app.use(cors());
app.use(express.json());

app.post('/api/auth/login', (req, res) => {
  res.json({
    token: 'mock-jwt-token',
    user: {
      id: 1,
      username: req.body.username,
      email: req.body.email || `${req.body.username}@example.com`
    }
  });
});

app.post('/api/auth/signup', (req, res) => {
  res.json({
    token: 'mock-jwt-token',
    user: {
      id: 1,
      username: req.body.username,
      email: req.body.email
    }
  });
});

app.get('/api/users/children', (req, res) => {
  res.json([
    {
      id: 1,
      name: 'Alex',
      age: 8,
      learningProfile: {
        attentionSpan: 15,
        preferredLearningStyle: 'visual',
        sensoryNeeds: ['reduced-audio', 'high-contrast']
      }
    },
    {
      id: 2,
      name: 'Sam',
      age: 10,
      learningProfile: {
        attentionSpan: 20,
        preferredLearningStyle: 'kinesthetic',
        sensoryNeeds: ['tactile-feedback']
      }
    }
  ]);
});

app.get('/api/content/recommendations/:childId', (req, res) => {
  res.json([
    {
      id: 1,
      title: 'Math Adventure',
      type: 'INTERACTIVE_GAME',
      subject: 'MATH',
      difficulty: 'EASY',
      estimatedDuration: 15,
      description: 'Fun counting game'
    },
    {
      id: 2,
      title: 'Reading Quest',
      type: 'STORY',
      subject: 'READING',
      difficulty: 'NORMAL',
      estimatedDuration: 20,
      description: 'Interactive story'
    }
  ]);
});

app.listen(8080, () => {
  console.log('Auth server running on http://localhost:8080');
});