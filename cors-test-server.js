const express = require('express');
const cors = require('cors');
const app = express();

// Enable CORS for all routes
app.use(cors({
  origin: 'http://localhost:3000',
  credentials: true
}));

app.use(express.json());

// Log all requests for debugging
app.use((req, res, next) => {
  console.log(`${new Date().toISOString()} - ${req.method} ${req.url}`);
  next();
});

// Mock endpoints
app.get('/api/content/recommendations/:childId', (req, res) => {
  const childId = req.params.childId;
  res.json({
    childId: parseInt(childId),
    suggestedDifficulty: 'NORMAL',
    recommendedSessionDurationMinutes: 15,
    breakRecommended: false,
    confidenceScore: 0.85,
    reasoningExplanation: 'Mock recommendations for testing CORS'
  });
});

app.get('/api/content/modules/:childId', (req, res) => {
  const childId = req.params.childId;
  
  // Generate different types of learning modules
  const modules = [
    {
      id: 'math-basics-1',
      title: 'Math Adventures: Addition & Subtraction',
      type: 'game',
      difficulty: 1,
      subject: 'Math',
      content: {
        description: 'Learn addition and subtraction through fun interactive games with visual aids and rewards',
        instructions: 'Solve math problems step by step. Use the visual helpers if you need them!',
        activities: [
          {
            id: 'math-addition-1',
            type: 'interactive',
            title: 'Addition Practice',
            description: 'Practice adding numbers with colorful visual aids',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 300, // 5 minutes
        breakThreshold: 10, // 10 seconds of inactivity
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 30,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 300000, // 5 minutes in milliseconds
        skillsTargeted: ['arithmetic', 'number-recognition', 'problem-solving'],
        ageRange: [5, 10],
      },
    },
    {
      id: 'reading-adventure-1',
      title: 'Reading Quest: Story Comprehension',
      type: 'game',
      difficulty: 1,
      subject: 'Reading',
      content: {
        description: 'Read engaging stories and answer questions to test your understanding',
        instructions: 'Read the story carefully, then answer questions about what you read!',
        activities: [
          {
            id: 'reading-story-1',
            type: 'interactive',
            title: 'Story Adventure',
            description: 'Read and understand an exciting story',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 600, // 10 minutes
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 20,
        visualComplexity: 3,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 600000, // 10 minutes
        skillsTargeted: ['reading-comprehension', 'vocabulary', 'critical-thinking'],
        ageRange: [6, 12],
      },
    },
    {
      id: 'memory-challenge-1',
      title: 'Memory Master: Pattern Matching',
      type: 'game',
      difficulty: 1,
      subject: 'Memory',
      content: {
        description: 'Improve your memory skills by matching pairs of cards and remembering patterns',
        instructions: 'Find matching pairs by flipping cards. Remember where each card is located!',
        activities: [
          {
            id: 'memory-matching-1',
            type: 'interactive',
            title: 'Card Matching Game',
            description: 'Match pairs of cards to improve memory',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 400, // 6-7 minutes
        breakThreshold: 12,
        difficultyAdjustment: 0.15,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 25,
        visualComplexity: 2,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 400000,
        skillsTargeted: ['working-memory', 'attention', 'pattern-recognition'],
        ageRange: [4, 14],
      },
    },
    {
      id: 'reasoning-puzzles-1',
      title: 'Brain Teasers: Logic & Reasoning',
      type: 'game',
      difficulty: 1,
      subject: 'Reasoning',
      content: {
        description: 'Solve puzzles that challenge your logical thinking and problem-solving skills',
        instructions: 'Look for patterns, use logic, and think step by step to solve each puzzle!',
        activities: [
          {
            id: 'reasoning-logic-1',
            type: 'interactive',
            title: 'Logic Puzzles',
            description: 'Solve reasoning and logic challenges',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 500, // 8+ minutes
        breakThreshold: 20,
        difficultyAdjustment: 0.2,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 15,
        visualComplexity: 4,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 500000,
        skillsTargeted: ['logical-reasoning', 'problem-solving', 'critical-thinking'],
        ageRange: [7, 16],
      },
    },
    {
      id: 'social-skills-1',
      title: 'Social Adventures: Making Friends',
      type: 'exercise',
      difficulty: 1,
      subject: 'Social Skills',
      content: {
        description: 'Learn important social skills through interactive scenarios and role-playing',
        instructions: 'Practice social situations and learn how to interact positively with others!',
        activities: [
          {
            id: 'social-interaction-1',
            type: 'interactive',
            title: 'Friendship Skills',
            description: 'Learn how to make and keep friends',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 450,
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 40,
        visualComplexity: 3,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 450000,
        skillsTargeted: ['social-interaction', 'empathy', 'communication'],
        ageRange: [5, 15],
      },
    },
    {
      id: 'emotional-regulation-1',
      title: 'Emotion Explorer: Understanding Feelings',
      type: 'exercise',
      difficulty: 1,
      subject: 'Emotional Regulation',
      content: {
        description: 'Learn to recognize, understand, and manage your emotions in healthy ways',
        instructions: 'Explore different emotions and practice techniques to stay calm and focused!',
        activities: [
          {
            id: 'emotion-recognition-1',
            type: 'interactive',
            title: 'Feeling Detective',
            description: 'Learn to identify and manage emotions',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 350,
        breakThreshold: 12,
        difficultyAdjustment: 0.1,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 35,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 350000,
        skillsTargeted: ['emotional-awareness', 'self-regulation', 'coping-strategies'],
        ageRange: [4, 16],
      },
    }
  ];

  // Return a random module or cycle through them based on childId
  const moduleIndex = parseInt(childId) % modules.length;
  const selectedModule = modules[moduleIndex];
  
  res.json([selectedModule]);
});

// Get all available modules for game selection
app.get('/api/content/all-modules', (req, res) => {
  const modules = [
    {
      id: 'math-basics-1',
      title: 'Math Adventures: Addition & Subtraction',
      type: 'game',
      difficulty: 1,
      subject: 'Math',
      content: {
        description: 'Learn addition and subtraction through fun interactive games with visual aids and rewards',
        instructions: 'Solve math problems step by step. Use the visual helpers if you need them!',
        activities: [
          {
            id: 'math-addition-1',
            type: 'interactive',
            title: 'Addition Practice',
            description: 'Practice adding numbers with colorful visual aids',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 300, // 5 minutes
        breakThreshold: 10, // 10 seconds of inactivity
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 30,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 300000, // 5 minutes in milliseconds
        skillsTargeted: ['arithmetic', 'number-recognition', 'problem-solving'],
        ageRange: [5, 10],
      },
    },
    {
      id: 'reading-adventure-1',
      title: 'Reading Quest: Story Comprehension',
      type: 'game',
      difficulty: 1,
      subject: 'Reading',
      content: {
        description: 'Read engaging stories and answer questions to test your understanding',
        instructions: 'Read the story carefully, then answer questions about what you read!',
        activities: [
          {
            id: 'reading-story-1',
            type: 'interactive',
            title: 'Story Adventure',
            description: 'Read and understand an exciting story',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 600, // 10 minutes
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 20,
        visualComplexity: 3,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 600000, // 10 minutes
        skillsTargeted: ['reading-comprehension', 'vocabulary', 'critical-thinking'],
        ageRange: [6, 12],
      },
    },
    {
      id: 'memory-challenge-1',
      title: 'Memory Master: Pattern Matching',
      type: 'game',
      difficulty: 1,
      subject: 'Memory',
      content: {
        description: 'Improve your memory skills by matching pairs of cards and remembering patterns',
        instructions: 'Find matching pairs by flipping cards. Remember where each card is located!',
        activities: [
          {
            id: 'memory-matching-1',
            type: 'interactive',
            title: 'Card Matching Game',
            description: 'Match pairs of cards to improve memory',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 400, // 6-7 minutes
        breakThreshold: 12,
        difficultyAdjustment: 0.15,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 25,
        visualComplexity: 2,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 400000,
        skillsTargeted: ['working-memory', 'attention', 'pattern-recognition'],
        ageRange: [4, 14],
      },
    },
    {
      id: 'reasoning-puzzles-1',
      title: 'Brain Teasers: Logic & Reasoning',
      type: 'game',
      difficulty: 1,
      subject: 'Reasoning',
      content: {
        description: 'Solve puzzles that challenge your logical thinking and problem-solving skills',
        instructions: 'Look for patterns, use logic, and think step by step to solve each puzzle!',
        activities: [
          {
            id: 'reasoning-logic-1',
            type: 'interactive',
            title: 'Logic Puzzles',
            description: 'Solve reasoning and logic challenges',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 500, // 8+ minutes
        breakThreshold: 20,
        difficultyAdjustment: 0.2,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 15,
        visualComplexity: 4,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 500000,
        skillsTargeted: ['logical-reasoning', 'problem-solving', 'critical-thinking'],
        ageRange: [7, 16],
      },
    },
    {
      id: 'social-skills-1',
      title: 'Social Adventures: Making Friends',
      type: 'exercise',
      difficulty: 1,
      subject: 'Social Skills',
      content: {
        description: 'Learn important social skills through interactive scenarios and role-playing',
        instructions: 'Practice social situations and learn how to interact positively with others!',
        activities: [
          {
            id: 'social-interaction-1',
            type: 'interactive',
            title: 'Friendship Skills',
            description: 'Learn how to make and keep friends',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 450,
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 40,
        visualComplexity: 3,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 450000,
        skillsTargeted: ['social-interaction', 'empathy', 'communication'],
        ageRange: [5, 15],
      },
    },
    {
      id: 'emotional-regulation-1',
      title: 'Emotion Explorer: Understanding Feelings',
      type: 'exercise',
      difficulty: 1,
      subject: 'Emotional Regulation',
      content: {
        description: 'Learn to recognize, understand, and manage your emotions in healthy ways',
        instructions: 'Explore different emotions and practice techniques to stay calm and focused!',
        activities: [
          {
            id: 'emotion-recognition-1',
            type: 'interactive',
            title: 'Feeling Detective',
            description: 'Learn to identify and manage emotions',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 350,
        breakThreshold: 12,
        difficultyAdjustment: 0.1,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 35,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 350000,
        skillsTargeted: ['emotional-awareness', 'self-regulation', 'coping-strategies'],
        ageRange: [4, 16],
      },
    }
  ];
  
  res.json(modules);
});

// Get specific module by ID
app.get('/api/content/module/:moduleId', (req, res) => {
  const moduleId = req.params.moduleId;
  
  const modules = [
    {
      id: 'math-basics-1',
      title: 'Math Adventures: Addition & Subtraction',
      type: 'game',
      difficulty: 1,
      subject: 'Math',
      content: {
        description: 'Learn addition and subtraction through fun interactive games with visual aids and rewards',
        instructions: 'Solve math problems step by step. Use the visual helpers if you need them!',
        activities: [
          {
            id: 'math-addition-1',
            type: 'interactive',
            title: 'Addition Practice',
            description: 'Practice adding numbers with colorful visual aids',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 300,
        breakThreshold: 10,
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 30,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 300000,
        skillsTargeted: ['arithmetic', 'number-recognition', 'problem-solving'],
        ageRange: [5, 10],
      },
    },
    {
      id: 'reading-adventure-1',
      title: 'Reading Quest: Story Comprehension',
      type: 'game',
      difficulty: 1,
      subject: 'Reading',
      content: {
        description: 'Read engaging stories and answer questions to test your understanding',
        instructions: 'Read the story carefully, then answer questions about what you read!',
        activities: [
          {
            id: 'reading-story-1',
            type: 'interactive',
            title: 'Story Adventure',
            description: 'Read and understand an exciting story',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 600,
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 20,
        visualComplexity: 3,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 600000,
        skillsTargeted: ['reading-comprehension', 'vocabulary', 'critical-thinking'],
        ageRange: [6, 12],
      },
    },
    {
      id: 'memory-challenge-1',
      title: 'Memory Master: Pattern Matching',
      type: 'game',
      difficulty: 1,
      subject: 'Memory',
      content: {
        description: 'Improve your memory skills by matching pairs of cards and remembering patterns',
        instructions: 'Find matching pairs by flipping cards. Remember where each card is located!',
        activities: [
          {
            id: 'memory-matching-1',
            type: 'interactive',
            title: 'Card Matching Game',
            description: 'Match pairs of cards to improve memory',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 400,
        breakThreshold: 12,
        difficultyAdjustment: 0.15,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 25,
        visualComplexity: 2,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 400000,
        skillsTargeted: ['working-memory', 'attention', 'pattern-recognition'],
        ageRange: [4, 14],
      },
    },
    {
      id: 'reasoning-puzzles-1',
      title: 'Brain Teasers: Logic & Reasoning',
      type: 'game',
      difficulty: 1,
      subject: 'Reasoning',
      content: {
        description: 'Solve puzzles that challenge your logical thinking and problem-solving skills',
        instructions: 'Look for patterns, use logic, and think step by step to solve each puzzle!',
        activities: [
          {
            id: 'reasoning-logic-1',
            type: 'interactive',
            title: 'Logic Puzzles',
            description: 'Solve reasoning and logic challenges',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 500,
        breakThreshold: 20,
        difficultyAdjustment: 0.2,
        rewardFrequency: 2,
      },
      sensoryRequirements: {
        soundLevel: 15,
        visualComplexity: 4,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 500000,
        skillsTargeted: ['logical-reasoning', 'problem-solving', 'critical-thinking'],
        ageRange: [7, 16],
      },
    },
    {
      id: 'social-skills-1',
      title: 'Social Adventures: Making Friends',
      type: 'exercise',
      difficulty: 1,
      subject: 'Social Skills',
      content: {
        description: 'Learn important social skills through interactive scenarios and role-playing',
        instructions: 'Practice social situations and learn how to interact positively with others!',
        activities: [
          {
            id: 'social-interaction-1',
            type: 'interactive',
            title: 'Friendship Skills',
            description: 'Learn how to make and keep friends',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 450,
        breakThreshold: 15,
        difficultyAdjustment: 0.1,
        rewardFrequency: 3,
      },
      sensoryRequirements: {
        soundLevel: 40,
        visualComplexity: 3,
        motionIntensity: 2,
      },
      metadata: {
        estimatedDuration: 450000,
        skillsTargeted: ['social-interaction', 'empathy', 'communication'],
        ageRange: [5, 15],
      },
    },
    {
      id: 'emotional-regulation-1',
      title: 'Emotion Explorer: Understanding Feelings',
      type: 'exercise',
      difficulty: 1,
      subject: 'Emotional Regulation',
      content: {
        description: 'Learn to recognize, understand, and manage your emotions in healthy ways',
        instructions: 'Explore different emotions and practice techniques to stay calm and focused!',
        activities: [
          {
            id: 'emotion-recognition-1',
            type: 'interactive',
            title: 'Feeling Detective',
            description: 'Learn to identify and manage emotions',
          }
        ]
      },
      adaptationRules: {
        maxDuration: 350,
        breakThreshold: 12,
        difficultyAdjustment: 0.1,
        rewardFrequency: 4,
      },
      sensoryRequirements: {
        soundLevel: 35,
        visualComplexity: 2,
        motionIntensity: 1,
      },
      metadata: {
        estimatedDuration: 350000,
        skillsTargeted: ['emotional-awareness', 'self-regulation', 'coping-strategies'],
        ageRange: [4, 16],
      },
    }
  ];
  
  const selectedModule = modules.find(m => m.id === moduleId);
  if (selectedModule) {
    res.json(selectedModule);
  } else {
    res.status(404).json({ error: 'Module not found' });
  }
});

app.post('/api/content/interactions', (req, res) => {
  console.log('Interaction recorded:', req.body);
  res.status(200).send();
});

// Sensory profile endpoints
app.get('/api/users/children/:childId/sensory-profile', (req, res) => {
  const childId = req.params.childId;
  res.json({
    id: 1,
    childId: parseInt(childId),
    soundSensitivity: 'medium',
    visualSensitivity: 'medium',
    motionSensitivity: 'medium',
    preferredColors: {
      background: '#ffffff',
      text: '#000000',
      accent: '#1976d2',
    },
    animationSpeed: 'normal',
    contrastLevel: 'normal',
    textSize: 'normal',
    soundEnabled: true,
    volume: 50,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  });
});

app.put('/api/users/children/:childId/sensory-profile', (req, res) => {
  const childId = req.params.childId;
  console.log('Sensory profile updated for child', childId, ':', req.body);
  res.json({
    ...req.body,
    id: 1,
    childId: parseInt(childId),
    updatedAt: new Date().toISOString(),
  });
});

app.post('/api/users/children/:childId/sensory-profile', (req, res) => {
  const childId = req.params.childId;
  console.log('Sensory profile created for child', childId, ':', req.body);
  res.json({
    ...req.body,
    id: 1,
    childId: parseInt(childId),
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  });
});

// Content adaptation endpoint
app.post('/api/content/adapt/:childId', (req, res) => {
  const childId = req.params.childId;
  const { currentDifficulty, performanceMetrics } = req.body;
  console.log('Content adaptation requested for child', childId, ':', req.body);
  
  // Mock adapted content based on performance
  const adaptedContent = {
    id: `adapted-${Date.now()}`,
    title: 'Adapted Learning Activity',
    type: 'game',
    difficulty: Math.max(1, Math.min(5, currentDifficulty + (performanceMetrics.accuracy > 0.8 ? 1 : -1))),
    subject: 'Adaptive Skills',
    content: {
      description: `Adapted content based on ${Math.round(performanceMetrics.accuracy * 100)}% accuracy`,
      instructions: 'This content has been adapted to your current skill level',
      activities: [
        {
          id: 'adapted-1',
          type: 'interactive',
          title: 'Skill Building',
          description: 'Practice activity adapted to your performance',
        }
      ]
    },
    adaptationRules: {
      maxDuration: 300,
      breakThreshold: 10,
      difficultyAdjustment: 0.1,
    },
    sensoryRequirements: {
      soundLevel: 50,
      visualComplexity: 3,
      motionIntensity: 2,
    },
    metadata: {
      estimatedDuration: 300,
      skillsTargeted: ['adaptive-learning', 'skill-building'],
      ageRange: [5, 14],
    },
  };
  
  res.json(adaptedContent);
});

// User management endpoints
app.get('/api/users/children', (req, res) => {
  const mockChildren = [
    {
      id: 1,
      name: 'Alex',
      age: 8,
      avatar: '👦',
      neurodivergences: ['ADHD'],
      learningPreferences: {
        preferredSubjects: ['Math', 'Memory'],
        difficultyLevel: 'EASY',
        sessionLength: 'short'
      },
      progress: {
        totalActivitiesCompleted: 45,
        currentStreak: 3,
        favoriteSubject: 'Math',
        averageAccuracy: 0.78
      }
    },
    {
      id: 2,
      name: 'Sam',
      age: 10,
      avatar: '👧',
      neurodivergences: ['Autism'],
      learningPreferences: {
        preferredSubjects: ['Reading', 'Social Skills'],
        difficultyLevel: 'NORMAL',
        sessionLength: 'medium'
      },
      progress: {
        totalActivitiesCompleted: 67,
        currentStreak: 7,
        favoriteSubject: 'Reading',
        averageAccuracy: 0.85
      }
    },
    {
      id: 3,
      name: 'Jordan',
      age: 12,
      avatar: '🧒',
      neurodivergences: ['ADHD', 'Dyslexia'],
      learningPreferences: {
        preferredSubjects: ['Reasoning', 'Emotional Regulation'],
        difficultyLevel: 'HARD',
        sessionLength: 'long'
      },
      progress: {
        totalActivitiesCompleted: 89,
        currentStreak: 12,
        favoriteSubject: 'Reasoning',
        averageAccuracy: 0.82
      }
    }
  ];
  
  res.json(mockChildren);
});

// Auth endpoints
app.post('/api/auth/signup', (req, res) => {
  console.log('Signup request:', req.body);
  const { email, password, firstName, lastName, role } = req.body;
  
  // Mock successful signup
  res.json({
    token: 'mock-jwt-token-' + Date.now(),
    email: email,
    firstName: firstName,
    lastName: lastName,
    role: role || 'PARENT',
    id: Math.floor(Math.random() * 1000)
  });
});

app.post('/api/auth/login', (req, res) => {
  console.log('Login request:', req.body);
  const { email, password } = req.body;
  
  // Mock successful login
  res.json({
    token: 'mock-jwt-token-' + Date.now(),
    email: email,
    firstName: 'Test',
    lastName: 'User',
    role: 'PARENT',
    id: 1
  });
});

app.get('/api/users/children/:childId', (req, res) => {
  const childId = parseInt(req.params.childId);
  const mockChildren = [
    {
      id: 1,
      name: 'Alex',
      age: 8,
      avatar: '👦',
      neurodivergences: ['ADHD'],
      learningPreferences: {
        preferredSubjects: ['Math', 'Memory'],
        difficultyLevel: 'EASY',
        sessionLength: 'short'
      },
      progress: {
        totalActivitiesCompleted: 45,
        currentStreak: 3,
        favoriteSubject: 'Math',
        averageAccuracy: 0.78
      }
    },
    {
      id: 2,
      name: 'Sam',
      age: 10,
      avatar: '👧',
      neurodivergences: ['Autism'],
      learningPreferences: {
        preferredSubjects: ['Reading', 'Social Skills'],
        difficultyLevel: 'NORMAL',
        sessionLength: 'medium'
      },
      progress: {
        totalActivitiesCompleted: 67,
        currentStreak: 7,
        favoriteSubject: 'Reading',
        averageAccuracy: 0.85
      }
    },
    {
      id: 3,
      name: 'Jordan',
      age: 12,
      avatar: '🧒',
      neurodivergences: ['ADHD', 'Dyslexia'],
      learningPreferences: {
        preferredSubjects: ['Reasoning', 'Emotional Regulation'],
        difficultyLevel: 'HARD',
        sessionLength: 'long'
      },
      progress: {
        totalActivitiesCompleted: 89,
        currentStreak: 12,
        favoriteSubject: 'Reasoning',
        averageAccuracy: 0.82
      }
    }
  ];
  
  const child = mockChildren.find(c => c.id === childId);
  if (child) {
    res.json(child);
  } else {
    res.status(404).json({ error: 'Child not found' });
  }
});

const PORT = 8081;
app.listen(PORT, () => {
  console.log(`CORS test server running on http://localhost:${PORT}`);
  console.log('Endpoints available:');
  console.log('  GET /api/content/recommendations/:childId');
  console.log('  GET /api/content/modules/:childId');
  console.log('  GET /api/content/all-modules');
  console.log('  GET /api/content/module/:moduleId');
  console.log('  POST /api/content/interactions');
  console.log('  POST /api/content/adapt/:childId');
  console.log('  GET /api/users/children');
  console.log('  GET /api/users/children/:childId');
  console.log('  GET /api/users/children/:childId/sensory-profile');
  console.log('  PUT /api/users/children/:childId/sensory-profile');
  console.log('  POST /api/users/children/:childId/sensory-profile');
  console.log('  POST /api/auth/signup');
  console.log('  POST /api/auth/login');
});