const STORAGE_KEY = 'stratega-site-language';

const translations = {
  'pt-BR': {
    eyebrow: 'Back-end · Java 25 · Spring Boot 4 · Arquitetura hexagonal',
    title: 'Uma API de finanças pessoais em que o domínio protege as próprias regras.',
    lead: 'Carteiras em várias moedas, dashboards, metas, despesas divididas entre amigos e lançamentos recorrentes, com portas e adaptadores para que as regras de negócio nunca dependam do framework nem do banco.',
    backend: 'Código do back-end',
    frontend: 'Código do front-end',
    meta: 'Projeto pessoal · a demo hospedada está fora do ar, o código roda localmente em minutos',
    featuresTitle: 'O que ele faz',
    f1Title: 'Carteiras flexíveis',
    f1Text:
      'Várias carteiras ao mesmo tempo, em moedas como BRL, USD, EUR e BTC, com saldo negativo permitido para que o cartão de crédito caiba no mesmo modelo.',
    f2Title: 'Dashboards analíticos',
    f2Text: 'Receitas, despesas por categoria e histórico de 30 a 365 dias, já no formato que os gráficos desenham.',
    f3Title: 'Metas de economia',
    f3Text:
      'Metas como uma viagem ou um carro recebem aportes e mostram o progresso, e o domínio recusa movimentos inválidos como aporte negativo.',
    f4Title: 'Despesas em grupo',
    f4Text:
      'Divida uma conta por valor exato, em partes iguais, por porcentagem ou por cotas, e receba as transferências sugeridas que quitam as dívidas de todos.',
    f5Title: 'Lançamentos recorrentes',
    f5Text: 'Compras parceladas e despesas fixas são criadas sozinhas, com o impacto projetado nos meses seguintes.',
    buildTitle: 'Como é construído',
    b1Title: 'Arquitetura hexagonal',
    b1Text:
      'domain, application, infrastructure e presentation em camadas separadas: entidades ricas e portas de repositório no núcleo, JPA, JWT e controllers REST como adaptadores em volta.',
    b2Title: 'Mappers escritos à mão',
    b2Text:
      'A conversão entre entidades JPA e objetos de domínio é código explícito, sem biblioteca de mapeamento, então todo campo que atravessa a fronteira aparece na revisão.',
    b3Title: 'Segurança por usuário',
    b3Text:
      'Spring Security com JWT sem estado coloca a identidade validada no contexto da requisição, e um usuário nunca age sobre os registros de outro.',
    b4Title: 'Cálculo financeiro testado',
    b4Text:
      '67 casos de teste com JUnit 5 e Mockito cobrem os cálculos e os relatórios do dashboard, com H2 nos testes e PostgreSQL em produção.',
    runTitle: 'Rode localmente',
    runText: 'Com o Java 25 instalado, clone o back-end e suba com o Maven:',
    runMeta: 'O Swagger abre em http://localhost:8081/swagger-ui/index.html',
    by: 'Um projeto pessoal de',
  },
};

const TITLES = {
  en: 'Stratega — a personal finance API with hexagonal architecture',
  'pt-BR': 'Stratega — API de finanças pessoais com arquitetura hexagonal',
};

const originals = new Map();
document.querySelectorAll('[data-i18n]').forEach((el) => originals.set(el, el.textContent));

const apply = (language) => {
  const isPt = language === 'pt-BR';
  const dict = translations['pt-BR'];
  document.documentElement.lang = isPt ? 'pt-BR' : 'en';
  document.title = TITLES[isPt ? 'pt-BR' : 'en'];
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    el.textContent = (isPt && dict[el.dataset.i18n]) || originals.get(el);
  });
  document.querySelectorAll('[data-lang]').forEach((b) => {
    b.setAttribute('aria-pressed', String(b.dataset.lang === (isPt ? 'pt-BR' : 'en')));
  });
};

const readStored = () => {
  try {
    return localStorage.getItem(STORAGE_KEY);
  } catch {
    return null;
  }
};

document.querySelectorAll('[data-lang]').forEach((button) => {
  button.addEventListener('click', () => {
    apply(button.dataset.lang);
    try {
      localStorage.setItem(STORAGE_KEY, button.dataset.lang);
    } catch {
      // Storage may be blocked; switching still works for this visit.
    }
  });
});

const stored = readStored();
apply(stored || (navigator.language && navigator.language.startsWith('pt') ? 'pt-BR' : 'en'));
