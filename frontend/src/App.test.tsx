import React from 'react';
import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import App from './App';

// Mock axios to avoid ES module issues
jest.mock('axios', () => ({
  default: {
    get: jest.fn(() => Promise.resolve({ data: {} })),
    post: jest.fn(() => Promise.resolve({ data: {} })),
    put: jest.fn(() => Promise.resolve({ data: {} })),
  },
}));

// Mock ResizeObserver for recharts
class ResizeObserverMock {
  observe = jest.fn();
  unobserve = jest.fn();
  disconnect = jest.fn();
}

global.ResizeObserver = ResizeObserverMock;

test('renders adaptive learning platform heading', () => {
  render(<App />);
  const headingElement = screen.getByText(/Adaptive Learning Platform/i);
  expect(headingElement).toBeInTheDocument();
});

test('renders navigation buttons', () => {
  render(<App />);
  const learningButton = screen.getByRole('button', { name: /learning/i });
  const progressButton = screen.getByRole('button', { name: /progress/i });
  expect(learningButton).toBeInTheDocument();
  expect(progressButton).toBeInTheDocument();
});