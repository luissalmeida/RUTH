const API_BASE = '/api/v1';
const CACHE_CARDAPIO_KEY = 'ruth_cardapio_cache_v2';
const SESSION_USER_KEY = 'ruth_user_session_v2';

const CARDAPIOS_EXEMPLO = {
    CAFE: {
        titulo: 'Cuscuz nordestino com ovos mexidos e pão francês',
        horario: '🕒 Café da Manhã • 07h00 às 08h30',
        resumo: 'Cuscuz de milho quentinho, ovos mexidos, pão francês na chapa, café com leite e mamão formosa.',
        vegetariano: 'Cuscuz com tofu mexido, geleia de frutas e leite vegetal',
        kcal: '420 kcal • Fonte de energia',
        secoes: [
            {
                titulo: 'Panificação & Raízes',
                itens: ['Cuscuz de milho no vapor', 'Pão francês integral e tradicional', 'Inhame cozido']
            },
            {
                titulo: 'Proteínas & Opção Vegetariana',
                itens: ['Ovos mexidos com orégano', 'Queijo minas frescal', 'Opção Veg: Pasta de grão-de-bico (Homus)']
            },
            {
                titulo: 'Frutas & Bebidas',
                itens: ['Mamão formosa e banana prata', 'Café preto, leite quente e suco de acerola']
            }
        ]
    },
    ALMOCO: {
        titulo: 'Frango grelhado ao molho de ervas',
        horario: '🕒 Almoço • 11h00 às 14h00',
        resumo: 'Arroz branco e integral, feijão carioca, farofa crocante, salada tropical e fruta da estação.',
        vegetariano: 'Moqueca de banana-da-terra com grão-de-bico',
        kcal: '780 kcal • Equilibrado',
        secoes: [
            {
                titulo: 'Prato Principal & Vegetariano',
                itens: ['Filé de frango grelhado ao molho de ervas finas', 'Opção Veg: Moqueca de banana-da-terra com grão-de-bico']
            },
            {
                titulo: 'Acompanhamentos & Guarnição',
                itens: ['Arroz branco soltinho e arroz integral', 'Feijão carioca temperado', 'Farofa crocante de cenoura e purê de abóbora']
            },
            {
                titulo: 'Salada, Sobremesa & Suco',
                itens: ['Alface crespa, tomate, beterraba ralada e manga', 'Sobremesa: Laranja ou doce de banana', 'Suco natural de maracujá']
            }
        ]
    },
    JANTAR: {
        titulo: 'Carne de sol acebolada com aipim',
        horario: '🕒 Janta • 17h30 às 20h00',
        resumo: 'Carne de sol suculenta, aipim cozido na manteiga de garrafa, arroz, feijão fradinho e salada fresca.',
        vegetariano: 'Escondidinho de aipim com lentilha e legumes salteados',
        kcal: '650 kcal • Refeição completa',
        secoes: [
            {
                titulo: 'Prato Principal & Vegetariano',
                itens: ['Carne de sol acebolada em tiras', 'Sopa cremosa de legumes', 'Opção Veg: Escondidinho de aipim com lentilha']
            },
            {
                titulo: 'Acompanhamentos & Guarnição',
                itens: ['Aipim cozido com toque de ervas', 'Arroz branco e integral', 'Feijão fradinho temperado']
            },
            {
                titulo: 'Salada, Sobremesa & Bebida',
                itens: ['Rúcula, tomate cereja e pepino', 'Sobremesa: Melancia em fatias', 'Suco de goiaba']
            }
        ]
    }
};

const NOMES_REFEICAO = {
    CAFE: 'Café',
    ALMOCO: 'Almoço',
    JANTAR: 'Janta'
};

let usuarioAtual = null;
let tarifaAtual = 24.00;
let refeicaoSelecionadaHome = 'ALMOCO';
let abaCardapioAtual = 'ALMOCO';
let metodoPagamentoSelecionado = 'PIX';
let pedidoPendente = null;
let timerInterval = null;
let notaSelecionada = 5;
let modoOfflineSimulado = false;

// Estado de Edição do CRUD de Feedback
let avaliacaoEmEdicaoId = null;
let reclamacaoEmEdicaoId = null;
let cacheAvaliacoesUsuario = [];
let cacheReclamacoesUsuario = [];

window.addEventListener('DOMContentLoaded', () => {
    const hoje = new Date().toISOString().split('T')[0];
    document.getElementById('app-rec-data').value = hoje;
    document.getElementById('app-rec-hora').value = new Date().toTimeString().slice(0, 5);

    const sessaoSalva = localStorage.getItem(SESSION_USER_KEY);
    if (sessaoSalva) {
        const dados = JSON.parse(sessaoSalva);
        aplicarUsuarioNaInterface(dados.usuario, dados.valorRefeicao);
        irParaTela('home');
    } else {
        irParaTela('splash');
    }

    alternarRefeicaoHome('ALMOCO');
    selecionarAbaCardapio('ALMOCO');
    sincronizarCardapioComServidor();

    window.addEventListener('online', sincronizarEstadoRede);
    window.addEventListener('offline', sincronizarEstadoRede);
});

function limparMensagem(msg) {
    if (!msg) return '';
    return msg
        .replace(/^(RU-\d+|RN-\d+|RF-\d+|RNF-\d+)\s*:\s*/i, '')
        .replace(/\s*\((RU-\d+|RN-\d+|RF-\d+|RNF-\d+)\)/gi, '');
}

function notificarApp(mensagem, tipo = 'info') {
    const toast = document.getElementById('phone-toast');
    toast.textContent = limparMensagem(mensagem);
    toast.className = `phone-toast ${tipo}`;
    toast.classList.remove('hidden');
    clearTimeout(toast._timeout);
    toast._timeout = setTimeout(() => toast.classList.add('hidden'), 4000);
}

// ==========================================================
// NAVEGAÇÃO ENTRE AS TELAS DO APLICATIVO
// ==========================================================
function irParaTela(nomeTela) {
    const telas = ['splash', 'login', 'cadastro', 'home', 'cardapio', 'pagamento', 'tickets', 'feedback', 'perfil'];
    telas.forEach(t => {
        const el = document.getElementById(`screen-${t}`);
        if (el) el.classList.toggle('hidden', t !== nomeTela);
    });

    const statusbar = document.getElementById('phone-statusbar');
    statusbar.classList.toggle('on-orange', nomeTela === 'splash');

    const telasComBottomNav = ['home', 'cardapio', 'pagamento', 'tickets', 'feedback', 'perfil'];
    const bottomNav = document.getElementById('phone-bottom-nav');
    bottomNav.classList.toggle('hidden', !telasComBottomNav.includes(nomeTela));

    ['home', 'cardapio', 'pagamento', 'tickets', 'feedback'].forEach(nav => {
        const btn = document.getElementById(`bnav-${nav}`);
        if (btn) btn.classList.toggle('active', nav === nomeTela);
    });

    document.getElementById('phone-screen').scrollTop = 0;

    if (nomeTela === 'tickets') carregarTicketsApp();
    if (nomeTela === 'feedback') {
        carregarAvaliacoesUsuarioApp();
        carregarReclamacoesUsuarioApp();
    }
}

// ==========================================================
// MODO OFFLINE (ACIONADO PELO ÍCONE WI-FI NA BARRA DE STATUS)
// ==========================================================
function estaOffline() {
    return modoOfflineSimulado || !navigator.onLine;
}

function alternarModoOffline() {
    modoOfflineSimulado = !modoOfflineSimulado;
    sincronizarEstadoRede();
    atualizarBadgeStatusCardapio();
}

function sincronizarEstadoRede() {
    const offline = estaOffline();
    const sbBadge = document.getElementById('sb-net-label');
    const homeBanner = document.getElementById('home-offline-banner');

    if (offline) {
        sbBadge.textContent = 'Offline';
        sbBadge.className = 'sb-net-pill offline';
        homeBanner.classList.remove('hidden');
    } else {
        sbBadge.textContent = 'Wi-Fi';
        sbBadge.className = 'sb-net-pill';
        homeBanner.classList.add('hidden');
    }
}

async function sincronizarCardapioComServidor() {
    try {
        if (!estaOffline()) {
            await fetch(`${API_BASE}/cardapios/hoje`);
            localStorage.setItem(CACHE_CARDAPIO_KEY, JSON.stringify({
                salvoEm: new Date().toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' }),
                cardapios: CARDAPIOS_EXEMPLO
            }));
        }
    } catch (_) {}
    atualizarBadgeStatusCardapio();
}

function atualizarBadgeStatusCardapio() {
    const pill = document.getElementById('app-cache-status');
    const cacheRaw = localStorage.getItem(CACHE_CARDAPIO_KEY);
    const cache = cacheRaw ? JSON.parse(cacheRaw) : { salvoEm: '09:41' };

    if (estaOffline()) {
        pill.className = 'cache-status-pill offline';
        pill.textContent = `Modo Offline • Exibindo cardápio salvo às ${cache.salvoEm}`;
    } else {
        pill.className = 'cache-status-pill';
        pill.textContent = `Cardápio do dia sincronizado`;
    }
}

// ==========================================================
// HOME E CARDÁPIO (CAFÉ, ALMOÇO E JANTA)
// ==========================================================
function alternarRefeicaoHome(tipo) {
    refeicaoSelecionadaHome = tipo;
    ['CAFE', 'ALMOCO', 'JANTAR'].forEach(r => {
        const btn = document.getElementById(`seg-${r.toLowerCase()}`);
        if (btn) btn.classList.toggle('active', r === tipo);
    });

    const dados = CARDAPIOS_EXEMPLO[tipo];
    document.getElementById('home-meal-time').textContent = dados.horario;
    document.getElementById('home-meal-title').textContent = dados.titulo;
    document.getElementById('home-meal-desc').textContent = dados.resumo;
    document.getElementById('home-meal-veg-text').textContent = dados.vegetariano;
    document.getElementById('home-meal-kcal').textContent = dados.kcal;
}

function irParaCompraRefeicaoAtual() {
    document.getElementById('pgto-refeicao-select').value = refeicaoSelecionadaHome;
    irParaTela('pagamento');
}

function selecionarAbaCardapio(tipo) {
    abaCardapioAtual = tipo;
    ['CAFE', 'ALMOCO', 'JANTAR'].forEach(r => {
        const btn = document.getElementById(`menu-tab-${r.toLowerCase()}`);
        if (btn) btn.classList.toggle('active', r === tipo);
    });

    const dados = CARDAPIOS_EXEMPLO[tipo];
    const container = document.getElementById('app-cardapio-detalhe');

    container.innerHTML = `
        <div class="menu-paper-sheet">
            <div class="menu-paper-header">
                <h3>${NOMES_REFEICAO[tipo]}</h3>
                <span>${dados.horario.replace('🕒 ', '')}</span>
            </div>
            ${dados.secoes.map(sec => `
                <div class="menu-section-block">
                    <div class="menu-section-title">● ${sec.titulo}</div>
                    <ul class="menu-items-ul">
                        ${sec.itens.map(item => `<li>${item}</li>`).join('')}
                    </ul>
                </div>
            `).join('')}
        </div>
    `;
}

// ==========================================================
// LOGIN E CADASTRO
// ==========================================================
async function realizarLogin() {
    const ident = document.getElementById('login-identificador').value.trim();
    const senha = document.getElementById('login-senha').value;

    if (!ident || !senha) {
        notificarApp('Informe seu CPF/Matrícula e sua senha.', 'erro');
        return;
    }

    try {
        const resp = await fetch(`${API_BASE}/usuarios/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ identificador: ident, senha })
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'CPF/Matrícula ou senha inválidos.');

        localStorage.setItem(SESSION_USER_KEY, JSON.stringify(data));
        aplicarUsuarioNaInterface(data.usuario, data.valorRefeicao);
        document.getElementById('login-senha').value = '';
        notificarApp(`Olá, ${data.usuario.nome.split(' ')[0]}!`, 'sucesso');
        irParaTela('home');
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

async function realizarCadastro() {
    const nome = document.getElementById('cad-nome').value.trim();
    const beneficio = document.getElementById('cad-beneficio').value;
    const cpfLimpo = document.getElementById('cad-cpf').value.replace(/\D/g, '');
    let matricula = document.getElementById('cad-matricula').value.trim();
    const senha = document.getElementById('cad-senha').value;
    const confirmarSenha = document.getElementById('cad-confirmar-senha').value;

    if (!senha || senha.length < 6) {
        notificarApp('A senha deve ter no mínimo 6 caracteres.', 'erro');
        return;
    }
    if (senha !== confirmarSenha) {
        notificarApp('As senhas digitadas não coincidem.', 'erro');
        return;
    }

    if (!matricula && beneficio === 'EXTERNO' && cpfLimpo.length === 11) {
        matricula = `EXT-${cpfLimpo}`;
    }

    try {
        const resp = await fetch(`${API_BASE}/usuarios`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nome, cpf: cpfLimpo, matricula, beneficio, senha })
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Erro ao cadastrar usuário.');

        notificarApp('Conta criada com sucesso!', 'sucesso');
        document.getElementById('login-identificador').value = data.cpf;
        document.getElementById('login-senha').value = senha;

        // Limpa campos sensíveis do cadastro
        document.getElementById('cad-senha').value = '';
        document.getElementById('cad-confirmar-senha').value = '';

        await realizarLogin();
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}


function aplicarUsuarioNaInterface(usuario, valorRefeicao) {
    usuarioAtual = usuario;
    tarifaAtual = Number(valorRefeicao);
    const formatado = `R$ ${tarifaAtual.toFixed(2).replace('.', ',')}`;
    const iniciais = usuario.nome.split(' ').slice(0, 2).map(p => p[0]).join('').toUpperCase();

    document.getElementById('home-user-info').textContent = `${usuario.nome} • Tarifa ${formatado}`;
    document.getElementById('home-avatar-initials').textContent = iniciais;
    document.getElementById('cardapio-avatar').textContent = iniciais;
    document.getElementById('pgto-avatar').textContent = iniciais;
    document.getElementById('fb-avatar').textContent = iniciais;

    document.getElementById('pgto-perfil-label').textContent = usuario.beneficio;
    document.getElementById('pgto-subtotal-label').textContent = formatado;
    document.getElementById('pgto-valor-total').textContent = formatado;

    document.getElementById('app-profile-details').innerHTML = `
        <strong>Nome:</strong> ${usuario.nome}<br>
        <strong>CPF:</strong> ${usuario.cpf}<br>
        <strong>Matrícula:</strong> ${usuario.matricula}<br>
        <strong>Categoria:</strong> ${usuario.beneficio}<br>
        <strong>Valor por refeição:</strong> ${formatado}
    `;
}

function fazerLogoutApp() {
    usuarioAtual = null;
    tarifaAtual = 24.00;
    localStorage.removeItem(SESSION_USER_KEY);
    document.getElementById('login-senha').value = '';
    document.getElementById('home-user-info').textContent = 'Visitante • Tarifa R$ 24,00';
    document.getElementById('pgto-perfil-label').textContent = 'EXTERNO';
    document.getElementById('pgto-subtotal-label').textContent = 'R$ 24,00';
    document.getElementById('pgto-valor-total').textContent = 'R$ 24,00';
    irParaTela('splash');
}

// ==========================================================
// PAGAMENTO E EMISSÃO DE TICKET
// ==========================================================
function selecionarMetodoPgto(metodo) {
    metodoPagamentoSelecionado = metodo;
    ['PIX', 'CREDITO', 'DEBITO'].forEach(m => {
        const card = document.getElementById(`card-metodo-${m}`);
        card.classList.toggle('active', m === metodo);
        card.querySelector('.pm-radio').textContent = m === metodo ? '●' : '○';
    });
}

async function iniciarPedidoApp() {
    if (!usuarioAtual) {
        notificarApp('Entre na sua conta para comprar um ticket.', 'erro');
        irParaTela('login');
        return;
    }

    const refeicao = document.getElementById('pgto-refeicao-select').value;

    try {
        const resp = await fetch(`${API_BASE}/pagamentos`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                usuarioId: usuarioAtual.id,
                metodo: metodoPagamentoSelecionado,
                refeicao
            })
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Erro ao iniciar pagamento.');

        notificarApp(data.mensagem, 'sucesso');

        if (data.ticket) {
            irParaTela('tickets');
            return;
        }

        pedidoPendente = {
            ...data.pagamento,
            refeicao,
            expiraEm: data.expiraEm
        };

        document.getElementById('app-checkout-box').classList.remove('hidden');
        document.getElementById('app-pix-code').textContent =
            `00020126580014BR.GOV.BCB.PIX0136RUTH-UESB-PGTO-${pedidoPendente.id}`;

        iniciarTimerCheckout(pedidoPendente.expiraEm);
        atualizarTentativasApp(pedidoPendente.id);
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

function iniciarTimerCheckout(expiraEmISO) {
    clearInterval(timerInterval);
    const fim = new Date(expiraEmISO).getTime();
    const display = document.getElementById('app-timer-display');

    timerInterval = setInterval(() => {
        const segs = Math.max(0, Math.floor((fim - Date.now()) / 1000));
        const mm = String(Math.floor(segs / 60)).padStart(2, '0');
        const ss = String(segs % 60).padStart(2, '0');
        display.textContent = `${mm}:${ss}`;
        if (segs <= 0) {
            clearInterval(timerInterval);
            display.textContent = 'Expirado';
        }
    }, 1000);
}

async function finalizarPagamentoApp(aprovado) {
    if (!pedidoPendente) return;

    try {
        const resp = await fetch(`${API_BASE}/pagamentos/${pedidoPendente.id}/confirmar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                refeicao: pedidoPendente.refeicao,
                aprovado
            })
        });
        const data = await resp.json();
        await atualizarTentativasApp(pedidoPendente.id);

        if (!resp.ok) throw new Error(data.mensagem || 'Não foi possível concluir o pagamento.');

        clearInterval(timerInterval);
        document.getElementById('app-checkout-box').classList.add('hidden');
        pedidoPendente = null;
        notificarApp('Pagamento aprovado e ticket disponível na carteira!', 'sucesso');
        irParaTela('tickets');
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

async function atualizarTentativasApp(pagamentoId) {
    try {
        const resp = await fetch(`${API_BASE}/pagamentos/${pagamentoId}/tentativas`);
        if (!resp.ok) return;
        const lista = await resp.json();
        document.getElementById('app-tentativas-log').innerHTML = lista
            .map(t => `<div>• <strong>${t.status}:</strong> ${limparMensagem(t.detalhe)}</div>`)
            .join('');
    } catch (_) {}
}

// ==========================================================
// CARTEIRA DIGITAL DE TICKETS
// ==========================================================
async function carregarTicketsApp() {
    const container = document.getElementById('app-tickets-lista');
    if (!usuarioAtual) {
        container.innerHTML = `<div class="mini-history-item">Entre na sua conta para ver seus tickets.</div>`;
        return;
    }

    try {
        const resp = await fetch(`${API_BASE}/tickets/usuario/${usuarioAtual.id}`);
        const tickets = await resp.json();

        if (!tickets.length) {
            container.innerHTML = `<div class="mini-history-item">Você ainda não possui tickets ativos.</div>`;
            return;
        }

        container.innerHTML = tickets.slice().reverse().map(t => {
            const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=${encodeURIComponent(t.qrCode)}`;
            const valor = t.pagamento ? Number(t.pagamento.valor).toFixed(2).replace('.', ',') : '0,00';
            const nomeRef = NOMES_REFEICAO[t.refeicao] || t.refeicao;
            return `
                <div class="digital-ticket ${t.status}">
                    <span class="ticket-badge ${t.status}">${t.status}</span>
                    <h3 style="margin-top:6px;">${nomeRef} • Ticket #${t.id}</h3>
                    <small style="color:#64748B;">Valor pago: R$ ${valor}</small>
                    <img class="ticket-qr-img" src="${qrUrl}" alt="QR Code">
                    <div class="ticket-code-text">${t.qrCode}</div>
                </div>
            `;
        }).join('');
    } catch (_) {
        container.innerHTML = `<div class="mini-history-item">Não foi possível carregar seus tickets.</div>`;
    }
}

// ==========================================================
// CRUD COMPLETO DE FEEDBACK (AVALIAÇÃO E OUVIDORIA)
// ==========================================================
function abrirFeedbackAba(aba) {
    irParaTela('feedback');
    document.getElementById('fb-tab-avaliar').classList.toggle('active', aba === 'avaliar');
    document.getElementById('fb-tab-ouvidoria').classList.toggle('active', aba === 'ouvidoria');
    document.getElementById('fb-pane-avaliar').classList.toggle('hidden', aba !== 'avaliar');
    document.getElementById('fb-pane-ouvidoria').classList.toggle('hidden', aba !== 'ouvidoria');
}

function selecionarEstrela(nota) {
    notaSelecionada = nota;
    document.querySelectorAll('#star-rating-row .star-btn').forEach(btn => {
        const val = Number(btn.dataset.val);
        btn.classList.toggle('active', val <= nota);
    });
}

// 1. CREATE & UPDATE de Avaliação
async function salvarAvaliacaoApp() {
    if (!usuarioAtual) {
        notificarApp('Entre na sua conta para enviar ou editar uma avaliação.', 'erro');
        return;
    }

    const payload = {
        usuarioId: usuarioAtual.id,
        refeicao: document.getElementById('app-aval-refeicao').value,
        nota: notaSelecionada,
        comentario: document.getElementById('app-aval-comentario').value
    };

    const editando = avaliacaoEmEdicaoId !== null;
    const url = editando ? `${API_BASE}/avaliacoes/${avaliacaoEmEdicaoId}` : `${API_BASE}/avaliacoes`;
    const metodo = editando ? 'PUT' : 'POST';

    try {
        const resp = await fetch(url, {
            method: metodo,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Não foi possível salvar a avaliação.');

        notificarApp(editando ? 'Avaliação atualizada com sucesso!' : 'Avaliação criada com sucesso!', 'sucesso');
        cancelarEdicaoAvaliacao();
        await carregarAvaliacoesUsuarioApp();
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

// 2. READ de Avaliação
async function carregarAvaliacoesUsuarioApp() {
    const container = document.getElementById('app-minhas-avaliacoes');
    if (!usuarioAtual) {
        container.innerHTML = `<div class="mini-history-item">Entre na sua conta para gerenciar seus feedbacks.</div>`;
        return;
    }
    try {
        const resp = await fetch(`${API_BASE}/avaliacoes/usuario/${usuarioAtual.id}`);
        cacheAvaliacoesUsuario = await resp.json();

        if (!cacheAvaliacoesUsuario.length) {
            container.innerHTML = `<div class="mini-history-item">Você ainda não cadastrou nenhuma avaliação.</div>`;
            return;
        }

        container.innerHTML = cacheAvaliacoesUsuario.slice().reverse().map(a => {
            const nomeRef = NOMES_REFEICAO[a.refeicao] || a.refeicao;
            return `
                <div class="mini-history-item">
                    <div class="crud-item-header">
                        <strong>${nomeRef} <span style="color:#94A3B8; font-weight:600;">#${a.id}</span></strong>
                        <span class="crud-item-stars">${'★'.repeat(a.nota)}${'☆'.repeat(5 - a.nota)} (${a.nota}/5)</span>
                    </div>
                    <p class="crud-item-comment">${a.comentario || 'Sem comentário escrito.'}</p>
                    <div class="crud-item-actions">
                        <button type="button" class="btn-crud-edit" onclick="prepararEdicaoAvaliacao(${a.id})">✎ Editar</button>
                        <button type="button" class="btn-crud-delete" onclick="excluirAvaliacaoApp(${a.id})">🗑 Apagar</button>
                    </div>
                </div>
            `;
        }).join('');
    } catch (_) {}
}

// Prepara o formulário superior com os dados da avaliação para edição (UPDATE)
function prepararEdicaoAvaliacao(id) {
    const item = cacheAvaliacoesUsuario.find(a => a.id === id);
    if (!item) return;

    avaliacaoEmEdicaoId = item.id;
    document.getElementById('app-aval-refeicao').value = item.refeicao;
    selecionarEstrela(item.nota);
    document.getElementById('app-aval-comentario').value = item.comentario || '';

    document.getElementById('box-form-avaliacao').classList.add('editing-mode');
    document.getElementById('badge-edicao-avaliacao').classList.remove('hidden');
    document.getElementById('texto-edicao-avaliacao').textContent = `Editando avaliação #${item.id}`;
    document.getElementById('btn-submit-avaliacao').textContent = 'Salvar alterações';
    document.getElementById('btn-cancel-avaliacao').classList.remove('hidden');

    document.getElementById('phone-screen').scrollTo({ top: 0, behavior: 'smooth' });
}

function cancelarEdicaoAvaliacao() {
    avaliacaoEmEdicaoId = null;
    document.getElementById('app-aval-comentario').value = '';
    selecionarEstrela(5);

    document.getElementById('box-form-avaliacao').classList.remove('editing-mode');
    document.getElementById('badge-edicao-avaliacao').classList.add('hidden');
    document.getElementById('btn-submit-avaliacao').textContent = 'Enviar feedback';
    document.getElementById('btn-cancel-avaliacao').classList.add('hidden');
}

// 3. DELETE de Avaliação
async function excluirAvaliacaoApp(id) {
    try {
        const resp = await fetch(`${API_BASE}/avaliacoes/${id}`, {
            method: 'DELETE'
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Erro ao excluir avaliação.');

        if (avaliacaoEmEdicaoId === id) {
            cancelarEdicaoAvaliacao();
        }
        notificarApp('Avaliação apagada com sucesso!', 'sucesso');
        await carregarAvaliacoesUsuarioApp();
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

// ==========================================================
// CRUD COMPLETO DE OUVIDORIA / RECLAMAÇÃO
// ==========================================================
async function salvarReclamacaoApp() {
    if (!usuarioAtual) {
        notificarApp('Entre na sua conta para registrar ou editar um relato.', 'erro');
        return;
    }

    const hora = document.getElementById('app-rec-hora').value || '12:00';
    const payload = {
        usuarioId: usuarioAtual.id,
        data: document.getElementById('app-rec-data').value,
        horario: hora.length === 5 ? `${hora}:00` : hora,
        midia: document.getElementById('app-rec-midia').value,
        descricao: document.getElementById('app-rec-desc').value
    };

    const editando = reclamacaoEmEdicaoId !== null;
    const url = editando ? `${API_BASE}/reclamacoes/${reclamacaoEmEdicaoId}` : `${API_BASE}/reclamacoes`;
    const metodo = editando ? 'PUT' : 'POST';

    try {
        const resp = await fetch(url, {
            method: metodo,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Erro ao salvar relato.');

        notificarApp(
            editando ? `Protocolo #${data.id} atualizado com sucesso!` : `Relato criado (Protocolo #${data.id})!`,
            'sucesso'
        );
        cancelarEdicaoReclamacao();
        await carregarReclamacoesUsuarioApp();
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}

async function carregarReclamacoesUsuarioApp() {
    const container = document.getElementById('app-minhas-reclamacoes');
    if (!usuarioAtual) {
        container.innerHTML = `<div class="mini-history-item">Entre na sua conta para gerenciar seus relatos.</div>`;
        return;
    }
    try {
        const resp = await fetch(`${API_BASE}/reclamacoes/usuario/${usuarioAtual.id}`);
        cacheReclamacoesUsuario = await resp.json();

        if (!cacheReclamacoesUsuario.length) {
            container.innerHTML = `<div class="mini-history-item">Nenhum relato registrado até o momento.</div>`;
            return;
        }

        container.innerHTML = cacheReclamacoesUsuario.slice().reverse().map(r => `
            <div class="mini-history-item">
                <div class="crud-item-header">
                    <strong>Protocolo #${r.id}</strong>
                    <span style="color:#64748B; font-size:0.74rem;">${r.data} às ${String(r.horario).slice(0, 5)}</span>
                </div>
                <p class="crud-item-comment">${r.descricao}</p>
                ${r.midia ? `<div style="font-size:0.72rem; color:#64748B; margin-bottom:8px;">📎 Anexo: ${r.midia}</div>` : ''}
                <div class="crud-item-actions">
                    <button type="button" class="btn-crud-edit" onclick="prepararEdicaoReclamacao(${r.id})">✎ Editar</button>
                    <button type="button" class="btn-crud-delete" onclick="excluirReclamacaoApp(${r.id})">🗑 Apagar</button>
                </div>
            </div>
        `).join('');
    } catch (_) {}
}

function prepararEdicaoReclamacao(id) {
    const item = cacheReclamacoesUsuario.find(r => r.id === id);
    if (!item) return;

    reclamacaoEmEdicaoId = item.id;
    document.getElementById('app-rec-data').value = item.data;
    document.getElementById('app-rec-hora').value = String(item.horario).slice(0, 5);
    document.getElementById('app-rec-midia').value = item.midia || '';
    document.getElementById('app-rec-desc').value = item.descricao || '';

    document.getElementById('box-form-reclamacao').classList.add('editing-mode');
    document.getElementById('badge-edicao-reclamacao').classList.remove('hidden');
    document.getElementById('texto-edicao-reclamacao').textContent = `Editando protocolo #${item.id}`;
    document.getElementById('btn-submit-reclamacao').textContent = 'Salvar alterações';
    document.getElementById('btn-cancel-reclamacao').classList.remove('hidden');

    document.getElementById('phone-screen').scrollTo({ top: 0, behavior: 'smooth' });
}

function cancelarEdicaoReclamacao() {
    reclamacaoEmEdicaoId = null;
    document.getElementById('app-rec-midia').value = '';
    document.getElementById('app-rec-desc').value = '';

    document.getElementById('box-form-reclamacao').classList.remove('editing-mode');
    document.getElementById('badge-edicao-reclamacao').classList.add('hidden');
    document.getElementById('btn-submit-reclamacao').textContent = 'Enviar relato';
    document.getElementById('btn-cancel-reclamacao').classList.add('hidden');
}

async function excluirReclamacaoApp(id) {
    try {
        const resp = await fetch(`${API_BASE}/reclamacoes/${id}`, {
            method: 'DELETE'
        });
        const data = await resp.json();
        if (!resp.ok) throw new Error(data.mensagem || 'Erro ao excluir relato.');

        if (reclamacaoEmEdicaoId === id) {
            cancelarEdicaoReclamacao();
        }
        notificarApp('Relato apagado com sucesso!', 'sucesso');
        await carregarReclamacoesUsuarioApp();
    } catch (e) {
        notificarApp(e.message, 'erro');
    }
}