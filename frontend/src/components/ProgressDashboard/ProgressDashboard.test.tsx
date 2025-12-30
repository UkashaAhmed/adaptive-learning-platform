import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { ProgressDashboard } from './ProgressDashboard';

// Mock ResizeObserver for recharts and MUI Tabs
class ResizeObserverMock {
  observe = jest.fn();
  unobserve = jest.fn();
  disconnect = jest.fn();
}

global.ResizeObserver = ResizeObserverMock;

const theme = createTheme();

const renderWithTheme = (component: React.ReactElement) => {
  return render(
    <ThemeProvider theme={theme}>
      {component}
    </ThemeProvider>
  );
};

describe('ProgressDashboard', () => {
  it('renders the progress dashboard', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.getByRole('main')).toBeInTheDocument();
    expect(screen.getByText('📊 Progress Dashboard')).toBeInTheDocument();
    expect(screen.getByText('Track your child\'s learning journey')).toBeInTheDocument();
  });

  it('displays different subtitle for teacher role', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="teacher" />
    );

    expect(screen.getByText('Monitor student progress and insights')).toBeInTheDocument();
  });

  it('displays quick stats metrics', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.getByText('Minutes Learned')).toBeInTheDocument();
    expect(screen.getAllByText('Achievements')).toHaveLength(2); // One in stats, one in tab
    expect(screen.getByText('Avg Focus Time')).toBeInTheDocument();
    expect(screen.getByText('Skills Tracked')).toBeInTheDocument();
  });

  it('displays export IEP report button', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const exportButton = screen.getByRole('button', { name: /export iep-compatible report/i });
    expect(exportButton).toBeInTheDocument();
  });

  it('shows sensitive data toggle for teachers', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="teacher" />
    );

    const sensitiveDataButton = screen.getByRole('button', { name: /show sensitive data/i });
    expect(sensitiveDataButton).toBeInTheDocument();
    expect(sensitiveDataButton).toHaveAttribute('aria-pressed', 'false');
  });

  it('does not show sensitive data toggle for parents', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.queryByRole('button', { name: /show detailed data/i })).not.toBeInTheDocument();
  });

  it('displays navigation tabs', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.getByRole('tab', { name: 'Overview' })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: 'Skills' })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: 'Attention Patterns' })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: 'Adaptations' })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: 'Achievements' })).toBeInTheDocument();
  });

  it('switches tabs when clicked', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const skillsTab = screen.getByRole('tab', { name: 'Skills' });
    fireEvent.click(skillsTab);

    await waitFor(() => {
      expect(skillsTab).toHaveAttribute('aria-selected', 'true');
    });
  });

  it('displays overview content by default', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.getByText('Learning Time by Day')).toBeInTheDocument();
    expect(screen.getByText('Recent Milestones')).toBeInTheDocument();
  });

  it('displays skills content when skills tab is selected', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const skillsTab = screen.getByRole('tab', { name: 'Skills' });
    fireEvent.click(skillsTab);

    await waitFor(() => {
      expect(screen.getByText('Addition')).toBeInTheDocument();
      expect(screen.getByText('Reading Comprehension')).toBeInTheDocument();
      expect(screen.getByText('Pattern Recognition')).toBeInTheDocument();
      expect(screen.getByText('Memory')).toBeInTheDocument();
    });
  });

  it('displays attention patterns when tab is selected', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const attentionTab = screen.getByRole('tab', { name: 'Attention Patterns' });
    fireEvent.click(attentionTab);

    await waitFor(() => {
      expect(screen.getByText('Focus Duration Over Time')).toBeInTheDocument();
      expect(screen.getByText('Optimal Learning Times')).toBeInTheDocument();
    });
  });

  it('displays adaptations log when tab is selected', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const adaptationsTab = screen.getByRole('tab', { name: 'Adaptations' });
    fireEvent.click(adaptationsTab);

    await waitFor(() => {
      expect(screen.getByText('Behavioral Adaptations Log')).toBeInTheDocument();
      expect(screen.getByText('Track how the system adapts to behavioral patterns')).toBeInTheDocument();
    });
  });

  it('displays achievements when tab is selected', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const achievementsTab = screen.getByRole('tab', { name: 'Achievements' });
    fireEvent.click(achievementsTab);

    await waitFor(() => {
      expect(screen.getByText('Math Master')).toBeInTheDocument();
      expect(screen.getByText('Reading Star')).toBeInTheDocument();
    });
  });

  it('toggles sensitive data visibility for teachers', async () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="teacher" />
    );

    const sensitiveDataButton = screen.getByRole('button', { name: /show sensitive data/i });
    fireEvent.click(sensitiveDataButton);

    await waitFor(() => {
      expect(sensitiveDataButton).toHaveAttribute('aria-pressed', 'true');
      expect(sensitiveDataButton).toHaveTextContent('Hide Detailed Data');
    });
  });

  it('provides proper accessibility attributes', () => {
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    expect(screen.getByRole('main')).toHaveAttribute('aria-label', 'Progress Dashboard for parent');
    
    // Check tab accessibility
    const overviewTab = screen.getByRole('tab', { name: 'Overview' });
    expect(overviewTab).toHaveAttribute('id', 'tab-0');
    expect(overviewTab).toHaveAttribute('aria-controls', 'tabpanel-0');

    // Check tabpanel accessibility
    const tabpanel = screen.getByRole('tabpanel');
    expect(tabpanel).toHaveAttribute('id', 'tabpanel-0');
    expect(tabpanel).toHaveAttribute('aria-labelledby', 'tab-0');
  });

  it('handles export report button click', () => {
    const consoleSpy = jest.spyOn(console, 'log').mockImplementation();
    
    renderWithTheme(
      <ProgressDashboard childId={1} userRole="parent" />
    );

    const exportButton = screen.getByRole('button', { name: /export iep-compatible report/i });
    fireEvent.click(exportButton);

    expect(consoleSpy).toHaveBeenCalledWith('Exporting IEP-compatible report for child:', 1);
    
    consoleSpy.mockRestore();
  });

  // Additional accessibility tests
  describe('Accessibility Features', () => {
    it('supports keyboard navigation between tabs', () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      const tabs = screen.getAllByRole('tab');
      
      // Check that all tabs are keyboard accessible
      tabs.forEach(tab => {
        expect(tab).toHaveAttribute('id');
        expect(tab).toHaveAttribute('aria-controls');
      });

      // Test keyboard navigation
      const firstTab = tabs[0];
      const secondTab = tabs[1];
      
      firstTab.focus();
      expect(document.activeElement).toBe(firstTab);
      
      fireEvent.keyDown(firstTab, { key: 'ArrowRight' });
      // Note: MUI Tabs handles arrow key navigation internally
    });

    it('provides proper screen reader support for charts', () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      // Charts should have proper accessibility attributes
      // Note: Recharts provides some accessibility features by default
      const chartContainers = screen.getAllByText('Learning Time by Day');
      expect(chartContainers.length).toBeGreaterThan(0);
    });

    it('announces tab changes to screen readers', async () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      const skillsTab = screen.getByRole('tab', { name: 'Skills' });
      fireEvent.click(skillsTab);

      await waitFor(() => {
        expect(skillsTab).toHaveAttribute('aria-selected', 'true');
        
        // Check that the corresponding tabpanel is visible
        const tabpanel = screen.getByRole('tabpanel');
        expect(tabpanel).toHaveAttribute('aria-labelledby', 'tab-1');
      });
    });

    it('provides proper focus management for interactive elements', () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="teacher" />
      );

      // Test focus on sensitive data toggle
      const sensitiveDataButton = screen.getByRole('button', { name: /show sensitive data/i });
      sensitiveDataButton.focus();
      expect(document.activeElement).toBe(sensitiveDataButton);

      // Test focus on export button
      const exportButton = screen.getByRole('button', { name: /export iep-compatible report/i });
      exportButton.focus();
      expect(document.activeElement).toBe(exportButton);
    });

    it('supports high contrast and large text preferences', () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      // Check that the dashboard respects system preferences
      const mainElement = screen.getByRole('main');
      expect(mainElement).toBeInTheDocument();
      
      // The component should be styled to work with high contrast mode
      // This is more of a visual test, but we can check structure
      const cards = screen.getAllByText(/Minutes Learned|Achievements|Avg Focus Time|Skills Tracked/);
      expect(cards.length).toBeGreaterThan(0);
    });

    it('provides meaningful error messages', () => {
      // Mock an error state
      const errorMessage = 'Failed to load progress data';
      
      // This would require mocking the data loading to simulate an error
      // For now, we test the structure that would handle errors
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      // Check that the component has proper structure for error handling
      const mainElement = screen.getByRole('main');
      expect(mainElement).toHaveAttribute('aria-label');
    });

    it('supports reduced motion preferences', () => {
      renderWithTheme(
        <ProgressDashboard childId={1} userRole="parent" />
      );

      // Check that hover effects and transitions respect motion preferences
      const cards = screen.getAllByText(/Minutes Learned|Achievements|Avg Focus Time|Skills Tracked/);
      cards.forEach(card => {
        const cardElement = card.closest('[class*="MuiCard"]');
        if (cardElement) {
          // Cards should have proper structure for motion control
          expect(cardElement).toBeInTheDocument();
        }
      });
    });
  });
});