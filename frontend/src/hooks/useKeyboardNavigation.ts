import { useEffect, RefObject } from 'react';

interface KeyboardNavigationOptions {
  onEscape?: () => void;
  onSpace?: () => void;
  onEnter?: () => void;
  onArrowUp?: () => void;
  onArrowDown?: () => void;
  onArrowLeft?: () => void;
  onArrowRight?: () => void;
  onTab?: (event: KeyboardEvent) => void;
  disabled?: boolean;
}

/**
 * Custom hook for handling keyboard navigation and accessibility
 * Provides keyboard shortcuts and focus management for neurodivergent users
 */
export const useKeyboardNavigation = (
  elementRef: RefObject<HTMLElement>,
  options: KeyboardNavigationOptions = {}
) => {
  const {
    onEscape,
    onSpace,
    onEnter,
    onArrowUp,
    onArrowDown,
    onArrowLeft,
    onArrowRight,
    onTab,
    disabled = false,
  } = options;

  useEffect(() => {
    if (disabled || !elementRef.current) return;

    const element = elementRef.current;

    const handleKeyDown = (event: KeyboardEvent) => {
      // Prevent default behavior for handled keys
      const handledKeys = ['Escape', 'Space', 'Enter', 'ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'];
      
      switch (event.key) {
        case 'Escape':
          if (onEscape) {
            event.preventDefault();
            onEscape();
          }
          break;

        case ' ':
        case 'Space':
          if (onSpace) {
            event.preventDefault();
            onSpace();
          }
          break;

        case 'Enter':
          if (onEnter) {
            event.preventDefault();
            onEnter();
          }
          break;

        case 'ArrowUp':
          if (onArrowUp) {
            event.preventDefault();
            onArrowUp();
          }
          break;

        case 'ArrowDown':
          if (onArrowDown) {
            event.preventDefault();
            onArrowDown();
          }
          break;

        case 'ArrowLeft':
          if (onArrowLeft) {
            event.preventDefault();
            onArrowLeft();
          }
          break;

        case 'ArrowRight':
          if (onArrowRight) {
            event.preventDefault();
            onArrowRight();
          }
          break;

        case 'Tab':
          if (onTab) {
            onTab(event);
          }
          break;

        default:
          break;
      }
    };

    // Add event listener
    element.addEventListener('keydown', handleKeyDown);

    // Ensure element is focusable
    if (!element.hasAttribute('tabindex')) {
      element.setAttribute('tabindex', '0');
    }

    // Cleanup
    return () => {
      element.removeEventListener('keydown', handleKeyDown);
    };
  }, [
    elementRef,
    onEscape,
    onSpace,
    onEnter,
    onArrowUp,
    onArrowDown,
    onArrowLeft,
    onArrowRight,
    onTab,
    disabled,
  ]);

  // Helper function to focus the element
  const focusElement = () => {
    if (elementRef.current) {
      elementRef.current.focus();
    }
  };

  // Helper function to manage focus trap (useful for modals/panels)
  const trapFocus = (event: KeyboardEvent) => {
    if (!elementRef.current) return;

    const focusableElements = elementRef.current.querySelectorAll(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    );
    
    const firstElement = focusableElements[0] as HTMLElement;
    const lastElement = focusableElements[focusableElements.length - 1] as HTMLElement;

    if (event.key === 'Tab') {
      if (event.shiftKey) {
        // Shift + Tab
        if (document.activeElement === firstElement) {
          event.preventDefault();
          lastElement.focus();
        }
      } else {
        // Tab
        if (document.activeElement === lastElement) {
          event.preventDefault();
          firstElement.focus();
        }
      }
    }
  };

  return {
    focusElement,
    trapFocus,
  };
};