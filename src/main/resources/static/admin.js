const API = '/api';
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const formatarData = (iso) => iso ? iso.split('-').reverse().join('/') : '';

// Config por entidade: campos do JSON e como exibir na tabela
const ENTIDADES = {
    bebidas: {
        singular: 'bebida', novo: 'Nova bebida', editar: 'Editar bebida',
        campos: ['nome', 'tipo', 'teorAlcoolico', 'descricao'],
        numericos: ['teorAlcoolico'],
        nome: (b) => b.nome,
        detalhe: (b) => [b.tipo, b.teorAlcoolico != null ? `${b.teorAlcoolico}%` : ''].filter(Boolean).join(' · '),
    },
    eventos: {
        singular: 'evento', novo: 'Novo evento', editar: 'Editar evento',
        campos: ['titulo', 'dataEvento', 'descricao'],
        numericos: [],
        nome: (e) => e.titulo,
        detalhe: (e) => formatarData(e.dataEvento),
    },
};

// ---------- Sessão ----------
let token = sessionStorage.getItem('token');

function mostrarTela() {
    const logado = !!token;
    document.getElementById('tela-login').hidden = logado;
    document.getElementById('tela-admin').hidden = !logado;
    document.getElementById('btn-sair').hidden = !logado;
    const usuario = document.getElementById('usuario-logado');
    usuario.hidden = !logado;
    usuario.textContent = logado ? `Olá, ${sessionStorage.getItem('login')}` : '';
    if (logado) Object.keys(ENTIDADES).forEach(listar);
}

function sair() {
    token = null;
    sessionStorage.clear();
    mostrarTela();
}

document.getElementById('form-login').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const erro = document.getElementById('erro-login');
    erro.textContent = '';
    const dados = Object.fromEntries(new FormData(ev.target));
    try {
        const res = await fetch(`${API}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados),
        });
        if (!res.ok) throw new Error(res.status === 401 ? 'Login ou senha inválidos' : `Erro ${res.status}`);
        const { token: t, login } = await res.json();
        token = t;
        sessionStorage.setItem('token', t);
        sessionStorage.setItem('login', login);
        ev.target.reset();
        mostrarTela();
    } catch (err) {
        erro.textContent = err.message;
    }
});
document.getElementById('btn-sair').addEventListener('click', sair);

// ---------- API autenticada ----------
async function api(path, opts = {}) {
    const res = await fetch(API + path, {
        ...opts,
        headers: { ...(opts.headers || {}), Authorization: `Bearer ${token}` },
    });
    if (res.status === 401) {
        sair();
        throw new Error('Sessão expirada, faça login novamente');
    }
    if (!res.ok) {
        let msg = `Erro ${res.status}`;
        try { msg = (await res.json()).message || msg; } catch { /* corpo sem JSON */ }
        throw new Error(msg);
    }
    return res.status === 204 ? null : res.json();
}

function avisar(texto, erro = false) {
    const el = document.getElementById('aviso');
    el.textContent = texto;
    el.className = erro ? 'aviso aviso--erro' : 'aviso';
    el.hidden = false;
    clearTimeout(avisar.t);
    avisar.t = setTimeout(() => (el.hidden = true), 4000);
}

// ---------- Listagem ----------
const cache = {};

async function listar(tipo) {
    const cfg = ENTIDADES[tipo];
    const el = document.getElementById(`lista-${tipo}`);
    try {
        cache[tipo] = await api(`/${tipo}`);
        el.innerHTML = cache[tipo].length ? `
            <table class="tabela">
                <thead><tr><th>Imagem</th><th>Nome</th><th>Detalhes</th><th>Ações</th></tr></thead>
                <tbody>${cache[tipo].map((item) => `
                    <tr>
                        <td>${item.imagemUrl ? `<img src="${esc(item.imagemUrl)}" alt="" class="miniatura">` : '—'}</td>
                        <td>${esc(cfg.nome(item))}</td>
                        <td>${esc(cfg.detalhe(item))}</td>
                        <td class="tabela__acoes">
                            <button class="btn btn--pequeno" data-editar="${item.id}">Editar</button>
                            <button class="btn btn--pequeno btn--perigo" data-excluir="${item.id}">Excluir</button>
                        </td>
                    </tr>`).join('')}
                </tbody>
            </table>` : `<p class="msg">Nenhum(a) ${cfg.singular} cadastrado(a).</p>`;
    } catch (err) {
        el.innerHTML = `<p class="msg msg--erro">${esc(err.message)}</p>`;
    }
}

// ---------- Formulário (criar/editar + upload) ----------
function limparForm(tipo) {
    const form = document.getElementById(`form-${tipo}`);
    form.reset();
    form.itemId.value = '';
    form.querySelector('[data-titulo]').textContent = ENTIDADES[tipo].novo;
    form.querySelector('[data-preview]').hidden = true;
}

function editar(tipo, id) {
    const item = cache[tipo].find((i) => i.id === id);
    if (!item) return;
    const form = document.getElementById(`form-${tipo}`);
    form.itemId.value = item.id;
    ENTIDADES[tipo].campos.forEach((c) => (form[c].value = item[c] ?? ''));
    form.imagem.value = '';
    form.querySelector('[data-titulo]').textContent = ENTIDADES[tipo].editar;
    const preview = form.querySelector('[data-preview]');
    preview.hidden = !item.imagemUrl;
    if (item.imagemUrl) preview.src = item.imagemUrl;
    form.scrollIntoView({ behavior: 'smooth' });
    form[ENTIDADES[tipo].campos[0]].focus();
}

async function salvar(tipo, form) {
    const cfg = ENTIDADES[tipo];
    const id = form.itemId.value;
    const dados = {};
    cfg.campos.forEach((c) => {
        const v = form[c].value.trim();
        dados[c] = v === '' ? null : cfg.numericos.includes(c) ? Number(v) : v;
    });

    const botao = form.querySelector('[type=submit]');
    botao.disabled = true;
    try {
        const salvo = await api(id ? `/${tipo}/${id}` : `/${tipo}`, {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados),
        });

        const arquivo = form.imagem.files[0];
        if (arquivo) {
            const fd = new FormData();
            fd.append('imagem', arquivo);
            try {
                await api(`/${tipo}/${salvo.id}/imagem`, { method: 'POST', body: fd });
            } catch (err) {
                // dados já foram salvos; só a imagem falhou
                avisar(`Dados salvos, mas a imagem falhou: ${err.message}`, true);
                limparForm(tipo);
                return listar(tipo);
            }
        }
        avisar(`${cfg.nome(salvo)} salvo(a) com sucesso.`);
        limparForm(tipo);
        listar(tipo);
    } catch (err) {
        avisar(err.message, true);
    } finally {
        botao.disabled = false;
    }
}

async function excluir(tipo, id) {
    const item = cache[tipo].find((i) => i.id === id);
    if (!item || !confirm(`Excluir "${ENTIDADES[tipo].nome(item)}"?`)) return;
    try {
        await api(`/${tipo}/${id}`, { method: 'DELETE' });
        avisar('Excluído com sucesso.');
        if (document.getElementById(`form-${tipo}`).itemId.value === String(id)) limparForm(tipo);
        listar(tipo);
    } catch (err) {
        avisar(err.message, true);
    }
}

// ---------- Eventos de UI ----------
Object.keys(ENTIDADES).forEach((tipo) => {
    const form = document.getElementById(`form-${tipo}`);
    form.addEventListener('submit', (ev) => { ev.preventDefault(); salvar(tipo, form); });
    form.querySelector('[data-cancelar]').addEventListener('click', () => limparForm(tipo));

    document.getElementById(`lista-${tipo}`).addEventListener('click', (ev) => {
        const b = ev.target.closest('button');
        if (!b) return;
        if (b.dataset.editar) editar(tipo, Number(b.dataset.editar));
        if (b.dataset.excluir) excluir(tipo, Number(b.dataset.excluir));
    });
});

document.querySelectorAll('.aba').forEach((aba) => aba.addEventListener('click', () => {
    document.querySelectorAll('.aba').forEach((a) => {
        const ativa = a === aba;
        a.classList.toggle('ativa', ativa);
        a.setAttribute('aria-selected', ativa);
        document.getElementById(`aba-${a.dataset.aba}`).hidden = !ativa;
    });
}));

mostrarTela();
