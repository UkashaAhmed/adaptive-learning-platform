import React, { useState, useEffect, useCallback, useContext, createContext } from 'react';

interface LocalizationConfig {
  defaultLanguage: string;
  supportedLanguages: string[];
  fallbackLanguage: string;
  autoDetect: boolean;
  persistPreference: boolean;
}

interface LanguageOption {
  code: string;
  name: string;
  nativeName: string;
  flag: string;
  rtl: boolean; // Right-to-left text direction
  neurodivergentSupport: {
    dyslexiaFriendlyFonts: string[];
    visualSupports: boolean;
    simplifiedGrammar: boolean;
    pictorialSupport: boolean;
  };
}

interface TranslationResource {
  [key: string]: string | TranslationResource;
}

interface LocalizationData {
  interface: TranslationResource;
  content: TranslationResource;
  accessibility: TranslationResource;
  instructions: TranslationResource;
  feedback: TranslationResource;
}

interface LocalizationContext {
  currentLanguage: string;
  availableLanguages: LanguageOption[];
  translations: LocalizationData;
  isLoading: boolean;
  error: string | null;
  changeLanguage: (languageCode: string) => Promise<void>;
  translate: (key: string, params?: Record<string, string>) => string;
  formatMessage: (key: string, params?: Record<string, any>) => string;
  getLanguageDirection: () => 'ltr' | 'rtl';
  getNeurodivergentSupport: () => LanguageOption['neurodivergentSupport'];
}

// Create context for localization
const LocalizationContext = createContext<LocalizationContext | null>(null);

// Supported languages with neurodivergent-specific features
const SUPPORTED_LANGUAGES: LanguageOption[] = [
  {
    code: 'en',
    name: 'English',
    nativeName: 'English',
    flag: '🇺🇸',
    rtl: false,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['OpenDyslexic', 'Lexie Readable', 'Arial'],
      visualSupports: true,
      simplifiedGrammar: true,
      pictorialSupport: true,
    },
  },
  {
    code: 'es',
    name: 'Spanish',
    nativeName: 'Español',
    flag: '🇪🇸',
    rtl: false,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['OpenDyslexic', 'Verdana', 'Arial'],
      visualSupports: true,
      simplifiedGrammar: true,
      pictorialSupport: true,
    },
  },
  {
    code: 'fr',
    name: 'French',
    nativeName: 'Français',
    flag: '🇫🇷',
    rtl: false,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['OpenDyslexic', 'Verdana', 'Tahoma'],
      visualSupports: true,
      simplifiedGrammar: true,
      pictorialSupport: true,
    },
  },
  {
    code: 'de',
    name: 'German',
    nativeName: 'Deutsch',
    flag: '🇩🇪',
    rtl: false,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['OpenDyslexic', 'Arial', 'Helvetica'],
      visualSupports: true,
      simplifiedGrammar: false, // German grammar is complex
      pictorialSupport: true,
    },
  },
  {
    code: 'zh',
    name: 'Chinese (Simplified)',
    nativeName: '简体中文',
    flag: '🇨🇳',
    rtl: false,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['SimSun', 'Microsoft YaHei', 'PingFang SC'],
      visualSupports: true,
      simplifiedGrammar: true,
      pictorialSupport: true,
    },
  },
  {
    code: 'ar',
    name: 'Arabic',
    nativeName: 'العربية',
    flag: '🇸🇦',
    rtl: true,
    neurodivergentSupport: {
      dyslexiaFriendlyFonts: ['Tahoma', 'Arial Unicode MS', 'Noto Sans Arabic'],
      visualSupports: true,
      simplifiedGrammar: true,
      pictorialSupport: true,
    },
  },
];

// Default configuration
const DEFAULT_CONFIG: LocalizationConfig = {
  defaultLanguage: 'en',
  supportedLanguages: SUPPORTED_LANGUAGES.map(lang => lang.code),
  fallbackLanguage: 'en',
  autoDetect: true,
  persistPreference: true,
};

/**
 * Custom hook for multilingual localization support
 * **Feature: adaptive-learning-platform, Property 19: Multilingual Localization**
 * **Validates: Requirements 8.5**
 */
export const useMultilingualLocalization = (config: Partial<LocalizationConfig> = {}) => {
  const finalConfig = { ...DEFAULT_CONFIG, ...config };
  
  const [currentLanguage, setCurrentLanguage] = useState<string>(finalConfig.defaultLanguage);
  const [translations, setTranslations] = useState<LocalizationData>({
    interface: {},
    content: {},
    accessibility: {},
    instructions: {},
    feedback: {},
  });
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Get available languages
  const availableLanguages = SUPPORTED_LANGUAGES.filter(lang => 
    finalConfig.supportedLanguages.includes(lang.code)
  );

  // Detect browser language
  const detectBrowserLanguage = useCallback((): string => {
    if (!finalConfig.autoDetect) return finalConfig.defaultLanguage;

    const browserLang = navigator.language.split('-')[0]; // Get language code without region
    return finalConfig.supportedLanguages.includes(browserLang) 
      ? browserLang 
      : finalConfig.fallbackLanguage;
  }, [finalConfig]);

  // Load translations for a specific language
  const loadTranslations = useCallback(async (languageCode: string): Promise<LocalizationData> => {
    try {
      // In a real implementation, this would fetch from an API or load from files
      // For now, we'll return mock translations
      const mockTranslations: LocalizationData = {
        interface: await getMockInterfaceTranslations(languageCode),
        content: await getMockContentTranslations(languageCode),
        accessibility: await getMockAccessibilityTranslations(languageCode),
        instructions: await getMockInstructionTranslations(languageCode),
        feedback: await getMockFeedbackTranslations(languageCode),
      };

      return mockTranslations;
    } catch (err) {
      console.error(`Failed to load translations for ${languageCode}:`, err);
      throw new Error(`Translation loading failed for ${languageCode}`);
    }
  }, []);

  // Change language
  const changeLanguage = useCallback(async (languageCode: string) => {
    if (!finalConfig.supportedLanguages.includes(languageCode)) {
      throw new Error(`Language ${languageCode} is not supported`);
    }

    setIsLoading(true);
    setError(null);

    try {
      const newTranslations = await loadTranslations(languageCode);
      setTranslations(newTranslations);
      setCurrentLanguage(languageCode);

      // Persist language preference
      if (finalConfig.persistPreference) {
        localStorage.setItem('adaptive-learning-language', languageCode);
      }

      // Update document language and direction
      document.documentElement.lang = languageCode;
      const language = availableLanguages.find(lang => lang.code === languageCode);
      if (language) {
        document.documentElement.dir = language.rtl ? 'rtl' : 'ltr';
        
        // Apply neurodivergent-friendly fonts if available
        if (language.neurodivergentSupport.dyslexiaFriendlyFonts.length > 0) {
          const fontFamily = language.neurodivergentSupport.dyslexiaFriendlyFonts.join(', ');
          document.documentElement.style.setProperty('--localization-font-family', fontFamily);
        }
      }

      console.log(`Language changed to: ${languageCode}`);
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to change language';
      setError(errorMessage);
      console.error('Language change failed:', errorMessage);
    } finally {
      setIsLoading(false);
    }
  }, [finalConfig, availableLanguages, loadTranslations]);

  // Translate a key with optional parameters
  const translate = useCallback((key: string, params?: Record<string, string>): string => {
    const keys = key.split('.');
    let value: any = translations;

    // Navigate through nested translation object
    for (const k of keys) {
      if (value && typeof value === 'object' && k in value) {
        value = value[k];
      } else {
        // Fallback to key if translation not found
        console.warn(`Translation not found for key: ${key}`);
        return key;
      }
    }

    if (typeof value !== 'string') {
      console.warn(`Translation value is not a string for key: ${key}`);
      return key;
    }

    // Replace parameters in translation
    if (params) {
      return Object.entries(params).reduce((text, [param, replacement]) => {
        return text.replace(new RegExp(`{{${param}}}`, 'g'), replacement);
      }, value);
    }

    return value;
  }, [translations]);

  // Format message with complex parameters
  const formatMessage = useCallback((key: string, params?: Record<string, any>): string => {
    const translation = translate(key);
    
    if (!params) return translation;

    // Handle pluralization
    if (params.count !== undefined) {
      const count = Number(params.count);
      const pluralKey = count === 1 ? `${key}.singular` : `${key}.plural`;
      const pluralTranslation = translate(pluralKey);
      
      if (pluralTranslation !== pluralKey) {
        return formatMessage(pluralKey, { ...params, count: count.toString() });
      }
    }

    // Handle date/time formatting
    if (params.date) {
      const date = new Date(params.date);
      const language = availableLanguages.find(lang => lang.code === currentLanguage);
      const locale = language ? `${language.code}-${language.code.toUpperCase()}` : 'en-US';
      
      params.date = date.toLocaleDateString(locale);
    }

    // Replace parameters
    return Object.entries(params).reduce((text, [param, value]) => {
      return text.replace(new RegExp(`{{${param}}}`, 'g'), String(value));
    }, translation);
  }, [translate, currentLanguage, availableLanguages]);

  // Get text direction for current language
  const getLanguageDirection = useCallback((): 'ltr' | 'rtl' => {
    const language = availableLanguages.find(lang => lang.code === currentLanguage);
    return language?.rtl ? 'rtl' : 'ltr';
  }, [currentLanguage, availableLanguages]);

  // Get neurodivergent support features for current language
  const getNeurodivergentSupport = useCallback((): LanguageOption['neurodivergentSupport'] => {
    const language = availableLanguages.find(lang => lang.code === currentLanguage);
    return language?.neurodivergentSupport || {
      dyslexiaFriendlyFonts: [],
      visualSupports: false,
      simplifiedGrammar: false,
      pictorialSupport: false,
    };
  }, [currentLanguage, availableLanguages]);

  // Initialize language on mount
  useEffect(() => {
    const initializeLanguage = async () => {
      let initialLanguage = finalConfig.defaultLanguage;

      // Check for persisted preference
      if (finalConfig.persistPreference) {
        const savedLanguage = localStorage.getItem('adaptive-learning-language');
        if (savedLanguage && finalConfig.supportedLanguages.includes(savedLanguage)) {
          initialLanguage = savedLanguage;
        }
      }

      // Auto-detect if no saved preference
      if (initialLanguage === finalConfig.defaultLanguage && finalConfig.autoDetect) {
        initialLanguage = detectBrowserLanguage();
      }

      // Only change language if it's different from current
      if (initialLanguage !== currentLanguage) {
        await changeLanguage(initialLanguage);
      }
    };

    initializeLanguage();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // Only run on mount

  return {
    currentLanguage,
    availableLanguages,
    translations,
    isLoading,
    error,
    changeLanguage,
    translate,
    formatMessage,
    getLanguageDirection,
    getNeurodivergentSupport,
  };
};

// Mock translation functions (in real implementation, these would fetch from APIs or files)
async function getMockInterfaceTranslations(languageCode: string): Promise<TranslationResource> {
  const translations: Record<string, TranslationResource> = {
    en: {
      navigation: {
        home: 'Home',
        activities: 'Activities',
        progress: 'Progress',
        settings: 'Settings',
      },
      buttons: {
        start: 'Start',
        pause: 'Pause',
        continue: 'Continue',
        finish: 'Finish',
        next: 'Next',
        previous: 'Previous',
        save: 'Save',
        cancel: 'Cancel',
      },
      common: {
        loading: 'Loading...',
        error: 'Error',
        success: 'Success!',
        tryAgain: 'Try Again',
        close: 'Close',
      },
    },
    es: {
      navigation: {
        home: 'Inicio',
        activities: 'Actividades',
        progress: 'Progreso',
        settings: 'Configuración',
      },
      buttons: {
        start: 'Comenzar',
        pause: 'Pausar',
        continue: 'Continuar',
        finish: 'Terminar',
        next: 'Siguiente',
        previous: 'Anterior',
        save: 'Guardar',
        cancel: 'Cancelar',
      },
      common: {
        loading: 'Cargando...',
        error: 'Error',
        success: '¡Éxito!',
        tryAgain: 'Intentar de nuevo',
        close: 'Cerrar',
      },
    },
    fr: {
      navigation: {
        home: 'Accueil',
        activities: 'Activités',
        progress: 'Progrès',
        settings: 'Paramètres',
      },
      buttons: {
        start: 'Commencer',
        pause: 'Pause',
        continue: 'Continuer',
        finish: 'Terminer',
        next: 'Suivant',
        previous: 'Précédent',
        save: 'Sauvegarder',
        cancel: 'Annuler',
      },
      common: {
        loading: 'Chargement...',
        error: 'Erreur',
        success: 'Succès!',
        tryAgain: 'Réessayer',
        close: 'Fermer',
      },
    },
  };

  return translations[languageCode] || translations.en;
}

async function getMockContentTranslations(languageCode: string): Promise<TranslationResource> {
  const translations: Record<string, TranslationResource> = {
    en: {
      activities: {
        math: {
          title: 'Math Adventures',
          description: 'Explore numbers and solve fun math problems!',
        },
        reading: {
          title: 'Reading Journey',
          description: 'Discover amazing stories and improve your reading skills!',
        },
        memory: {
          title: 'Memory Games',
          description: 'Challenge your memory with fun exercises!',
        },
      },
    },
    es: {
      activities: {
        math: {
          title: 'Aventuras Matemáticas',
          description: '¡Explora números y resuelve problemas matemáticos divertidos!',
        },
        reading: {
          title: 'Viaje de Lectura',
          description: '¡Descubre historias increíbles y mejora tus habilidades de lectura!',
        },
        memory: {
          title: 'Juegos de Memoria',
          description: '¡Desafía tu memoria con ejercicios divertidos!',
        },
      },
    },
    fr: {
      activities: {
        math: {
          title: 'Aventures Mathématiques',
          description: 'Explorez les nombres et résolvez des problèmes mathématiques amusants!',
        },
        reading: {
          title: 'Voyage de Lecture',
          description: 'Découvrez des histoires incroyables et améliorez vos compétences en lecture!',
        },
        memory: {
          title: 'Jeux de Mémoire',
          description: 'Défiez votre mémoire avec des exercices amusants!',
        },
      },
    },
  };

  return translations[languageCode] || translations.en;
}

async function getMockAccessibilityTranslations(languageCode: string): Promise<TranslationResource> {
  const translations: Record<string, TranslationResource> = {
    en: {
      screenReader: {
        skipToContent: 'Skip to main content',
        navigationMenu: 'Navigation menu',
        currentPage: 'Current page',
        loading: 'Content is loading',
        error: 'An error occurred',
      },
      keyboard: {
        instructions: 'Use arrow keys to navigate, Enter to select, Escape for menu',
        shortcuts: 'Keyboard shortcuts available',
      },
    },
    es: {
      screenReader: {
        skipToContent: 'Saltar al contenido principal',
        navigationMenu: 'Menú de navegación',
        currentPage: 'Página actual',
        loading: 'El contenido se está cargando',
        error: 'Ocurrió un error',
      },
      keyboard: {
        instructions: 'Usa las flechas para navegar, Enter para seleccionar, Escape para el menú',
        shortcuts: 'Atajos de teclado disponibles',
      },
    },
    fr: {
      screenReader: {
        skipToContent: 'Aller au contenu principal',
        navigationMenu: 'Menu de navigation',
        currentPage: 'Page actuelle',
        loading: 'Le contenu se charge',
        error: 'Une erreur s\'est produite',
      },
      keyboard: {
        instructions: 'Utilisez les flèches pour naviguer, Entrée pour sélectionner, Échap pour le menu',
        shortcuts: 'Raccourcis clavier disponibles',
      },
    },
  };

  return translations[languageCode] || translations.en;
}

async function getMockInstructionTranslations(languageCode: string): Promise<TranslationResource> {
  const translations: Record<string, TranslationResource> = {
    en: {
      general: {
        welcome: 'Welcome to your learning adventure!',
        getStarted: 'Let\'s get started with some fun activities.',
        takeBreak: 'Great job! Take a break when you need one.',
      },
      activities: {
        clickToStart: 'Click the button to start the activity',
        followInstructions: 'Follow the instructions on screen',
        askForHelp: 'Ask for help if you need it',
      },
    },
    es: {
      general: {
        welcome: '¡Bienvenido a tu aventura de aprendizaje!',
        getStarted: 'Comencemos con algunas actividades divertidas.',
        takeBreak: '¡Buen trabajo! Toma un descanso cuando lo necesites.',
      },
      activities: {
        clickToStart: 'Haz clic en el botón para comenzar la actividad',
        followInstructions: 'Sigue las instrucciones en pantalla',
        askForHelp: 'Pide ayuda si la necesitas',
      },
    },
    fr: {
      general: {
        welcome: 'Bienvenue dans votre aventure d\'apprentissage!',
        getStarted: 'Commençons par quelques activités amusantes.',
        takeBreak: 'Bon travail! Prenez une pause quand vous en avez besoin.',
      },
      activities: {
        clickToStart: 'Cliquez sur le bouton pour commencer l\'activité',
        followInstructions: 'Suivez les instructions à l\'écran',
        askForHelp: 'Demandez de l\'aide si vous en avez besoin',
      },
    },
  };

  return translations[languageCode] || translations.en;
}

async function getMockFeedbackTranslations(languageCode: string): Promise<TranslationResource> {
  const translations: Record<string, TranslationResource> = {
    en: {
      positive: {
        excellent: 'Excellent work!',
        greatJob: 'Great job!',
        wellDone: 'Well done!',
        keepGoing: 'Keep going!',
        amazing: 'Amazing!',
      },
      encouragement: {
        tryAgain: 'That\'s okay, try again!',
        almostThere: 'You\'re almost there!',
        dontGiveUp: 'Don\'t give up!',
        learningTogether: 'We\'re learning together!',
      },
    },
    es: {
      positive: {
        excellent: '¡Excelente trabajo!',
        greatJob: '¡Buen trabajo!',
        wellDone: '¡Bien hecho!',
        keepGoing: '¡Sigue así!',
        amazing: '¡Increíble!',
      },
      encouragement: {
        tryAgain: '¡Está bien, inténtalo de nuevo!',
        almostThere: '¡Ya casi lo tienes!',
        dontGiveUp: '¡No te rindas!',
        learningTogether: '¡Estamos aprendiendo juntos!',
      },
    },
    fr: {
      positive: {
        excellent: 'Excellent travail!',
        greatJob: 'Bon travail!',
        wellDone: 'Bien fait!',
        keepGoing: 'Continue!',
        amazing: 'Incroyable!',
      },
      encouragement: {
        tryAgain: 'C\'est bon, essaie encore!',
        almostThere: 'Tu y es presque!',
        dontGiveUp: 'N\'abandonne pas!',
        learningTogether: 'Nous apprenons ensemble!',
      },
    },
  };

  return translations[languageCode] || translations.en;
}

// Context provider component
export const LocalizationProvider: React.FC<{ 
  children: React.ReactNode;
  config?: Partial<LocalizationConfig>;
}> = ({ children, config }) => {
  const localization = useMultilingualLocalization(config);
  
  return (
    <LocalizationContext.Provider value={localization}>
      {children}
    </LocalizationContext.Provider>
  );
};

// Hook to use localization context
export const useLocalization = (): LocalizationContext => {
  const context = useContext(LocalizationContext);
  if (!context) {
    throw new Error('useLocalization must be used within a LocalizationProvider');
  }
  return context;
};