import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { JhiEventManager } from 'ng-jhipster';

import { SERVER_API_URL } from 'app/app.constants';
import { LoginModalService, AccountService, Account } from 'app/core';

export interface IChatMessage {
  sender: 'user' | 'bot';
  text: string;
  timestamp: string;
  intent?: string;
  analysis?: any;
  bahrDetail?: any;
  suggestions?: string[];
}

export interface IQuickSuggestion {
  label: string;
  prompt: string;
}

@Component({
  selector: 'jhi-home',
  templateUrl: './home.component.html',
  styleUrls: ['home.scss']
})
export class HomeComponent implements OnInit {
  account: Account;
  modalRef: NgbModalRef;
  userMessage = '';
  isBotTyping = false;
  chatMessages: IChatMessage[] = [];
  quickSuggestions: IQuickSuggestion[] = [
    {
      label: '📜 Les 16 Mers (البحور الـ 16)',
      prompt: 'Quels sont les 16 بحور de la poésie arabe d\'Al-Khalil ?'
    },
    {
      label: '🔍 Scander Imru\' al-Qais (الطويل)',
      prompt: 'قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ'
    },
    {
      label: '⚔️ Scander Al-Mutanabbī (البسيط)',
      prompt: 'Explique le Bahr Al-Basit et analyse le vers d\'Al-Mutanabbi'
    },
    {
      label: '🧮 Fibonacci & Logique Tripolaire',
      prompt: 'Quel est le lien entre la suite de Fibonacci, l\'interdiction de 00 et le codage tripolaire FiboTri ?'
    },
    {
      label: '⚖️ Les 8 Tafā\'īl (التفاعيل الثمانية)',
      prompt: 'Quelles sont les 8 Tafā\'īl fondamentales, le Sabab et le Watid ?'
    },
    {
      label: '✨ Démo Sandhi (ال الشمسية والقمرية)',
      prompt: 'Analyse : كَتَبَ الشَّاعِرُ قَصِيدَةً جَمِيلَةً'
    }
  ];

  constructor(
    private accountService: AccountService,
    private loginModalService: LoginModalService,
    private eventManager: JhiEventManager,
    private http: HttpClient
  ) {}

  ngOnInit() {
    this.accountService.identity().then((account: Account) => {
      this.account = account;
    });
    this.registerAuthenticationSuccess();
    this.initWelcomeChat();
    this.loadSuggestions();
  }

  registerAuthenticationSuccess() {
    this.eventManager.subscribe('authenticationSuccess', message => {
      this.accountService.identity().then(account => {
        this.account = account;
      });
    });
  }

  isAuthenticated() {
    return this.accountService.isAuthenticated();
  }

  login() {
    this.modalRef = this.loginModalService.open();
  }

  initWelcomeChat() {
    this.chatMessages = [
      {
        sender: 'bot',
        text:
          '👋 مَرْحَبًا بِكُمْ — Bienvenue sur Metarabia ! Je suis Al-Khalīl AI, votre assistant conversationnel dédié à la Poésie Arabe (\'Ilm al-\'Arūḍ), aux 16 Mers poétiques (Buḥūr) et au moteur neuro-symbolique FiboTri-Tachkil.\n\n' +
          'Posez-moi une question en français ou en arabe, ou envoyez un vers vocalisé (الصدر / العجز) pour obtenir sa scansion binaire RTL, ses codes tripolaires et sa mer poétique !',
        timestamp: this.getCurrentTime(),
        intent: 'WELCOME_HELP',
        suggestions: [
          'Quels sont les 16 بحور de la poésie arabe d\'Al-Khalil ?',
          'قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ',
          'Explique le Bahr Al-Kamil (B5)'
        ]
      }
    ];
  }

  loadSuggestions() {
    this.http.get<IQuickSuggestion[]>(SERVER_API_URL + 'api/chatbot/suggestions').subscribe(
      data => {
        if (data && data.length > 0) {
          this.quickSuggestions = data;
        }
      },
      () => {}
    );
  }

  sendMessage(customPrompt?: string) {
    const promptToSend = customPrompt !== undefined ? customPrompt.trim() : this.userMessage.trim();
    if (!promptToSend || this.isBotTyping) {
      return;
    }

    this.chatMessages.push({
      sender: 'user',
      text: promptToSend,
      timestamp: this.getCurrentTime()
    });

    if (customPrompt === undefined) {
      this.userMessage = '';
    }
    this.isBotTyping = true;

    this.http.post<any>(SERVER_API_URL + 'api/chatbot/ask', { message: promptToSend }).subscribe(
      res => {
        this.isBotTyping = false;
        this.chatMessages.push({
          sender: 'bot',
          text: res && res.reply ? res.reply : 'Réponse reçue.',
          timestamp: this.getCurrentTime(),
          intent: res ? res.intent : undefined,
          analysis: res ? res.analysis : undefined,
          bahrDetail: res ? res.bahrDetail : undefined,
          suggestions: res ? res.suggestions : undefined
        });
      },
      () => {
        this.isBotTyping = false;
        this.chatMessages.push({
          sender: 'bot',
          text: '⚠️ Une erreur de communication avec le serveur est survenue. Veuillez réessayer.',
          timestamp: this.getCurrentTime()
        });
      }
    );
  }

  clearChat() {
    this.initWelcomeChat();
  }

  private getCurrentTime(): string {
    const now = new Date();
    const hours = ('0' + now.getHours()).slice(-2);
    const minutes = ('0' + now.getMinutes()).slice(-2);
    return hours + ':' + minutes;
  }
}
