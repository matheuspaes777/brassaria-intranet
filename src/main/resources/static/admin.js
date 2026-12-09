// Painel administrativo (depende de common.js). O servidor também valida o perfil em cada chamada.
if (sessao.obter()?.perfil !== 'ADMIN') location.replace('login.html');

// Config por entidade: campos do JSON e como exibir na tabela
const ENTIDADES = {
    bebidas: {
        singular: 'bebida', novo: 'Nova bebida', editar: 'Editar bebida',
        campos: ['nome', 'tipo', 'teorAlcoolico', 'preco', 'descricao'],
        numericos: ['teorAlcoolico', 'preco'],
        nome: (b) => b.nome,
        detalhe: (b) => [b.tipo, b.teorAlcoolico != null ? `${b.teorAlcoolico}%` : '', b.preco != null ? formatarPreco(b.preco) : ''].filter(Boolean).join(' · '),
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
document.getElementById('usuario-logado').textContent = `Olá, ${sessao.obter()?.nome ?? ''}`;
document.getElementById('btn-sair').addEventListener('click', sair);

// sessão expirada ou sem permissão volta para o login
async function apiAdmin(path, opts) {
    try {
        return await api(path, opts);
    } catch (err) {
        if (err.status === 401 || err.status === 403) location.replace('login.html');
        throw err;
    }
}

// ---------- Visão geral ----------
async function carregarResumo() {
    const el = document.getElementById('resumo');
    try {
        const r = await apiAdmin('/admin/resumo');
        el.innerHTML = `
            <div class="numeros">
                <div class="painel"><strong>${r.clientes}</strong> clientes</div>
                <div class="painel"><strong>${r.bebidas}</strong> bebidas</div>
                <div class="painel"><strong>${r.eventos}</strong> eventos</div>
            </div>
            <div class="painel">
                <h2>Inscrições por evento</h2>
                <table class="tabela">
                    <thead><tr><th>Evento</th><th>Inscritos</th></tr></thead>
                    <tbody>${r.inscricoes.map((i) => `<tr><td>${esc(i.evento)}</td><td>${i.total}</td></tr>`).join('')}</tbody>
                </table>
            </div>`;
    } catch (err) {
        el.innerHTML = `<p class="msg msg--erro">${esc(err.message)}</p>`;
    }
}
function avisar(texto, erro = false) {
    const el = document.getElementById('aviso');
    el.textContent = texto;
    el.className = erro ? 'aviso aviso--erro' : 'aviso';
    el.hidden = false;
    clearTimeout(avisar.t);
    avisar.t = setTimeout(() => (el.hidden = true), 4000);
}

// ---------- Pedidos ----------
async function carregarPedidos() {
    const el = document.getElementById('pedidos');
    try {
        const pedidos = await apiAdmin('/admin/pedidos');
        el.innerHTML = pedidos.length ? tabelaPedidos(pedidos, true) : '<p class="msg">Nenhum pedido ainda.</p>';
    } catch (err) {
        el.innerHTML = `<p class="msg msg--erro">${esc(err.message)}</p>`;
    }
}

// ---------- Listagem ----------
const cache = {};

async function listar(tipo) {
    const cfg = ENTIDADES[tipo];
    const el = document.getElementById(`lista-${tipo}`);
    try {
        cache[tipo] = await apiAdmin(`/${tipo}`);
        el.innerHTML = cache[tipo].length ? `
            <table class="tabela empilhada">
                <thead><tr><th>Imagem</th><th>Nome</th><th>Detalhes</th><th>Ações</th></tr></thead>
                <tbody>${cache[tipo].map((item) => `
                    <tr>
                        <td data-th="Imagem">${item.imagemUrl ? `<img src="${esc(item.imagemUrl)}" alt="" class="miniatura">` : '—'}</td>
                        <td data-th="Nome">${esc(cfg.nome(item))}</td>
                        <td data-th="Detalhes">${esc(cfg.detalhe(item))}</td>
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
        const salvo = await apiAdmin(id ? `/${tipo}/${id}` : `/${tipo}`, {
            method: id ? 'PUT' : 'POST',
            body: dados,
        });

        const arquivo = form.imagem.files[0];
        if (arquivo) {
            const fd = new FormData();
            fd.append('imagem', arquivo);
            try {
                await apiAdmin(`/${tipo}/${salvo.id}/imagem`, { method: 'POST', body: fd });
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
        await apiAdmin(`/${tipo}/${id}`, { method: 'DELETE' });
        avisar('Excluído com sucesso.');
        carregarResumo();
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
    if (aba.dataset.aba === 'pedidos') carregarPedidos();
    document.querySelectorAll('.aba').forEach((a) => {
        const ativa = a === aba;
        a.classList.toggle('ativa', ativa);
        a.setAttribute('aria-selected', ativa);
        document.getElementById(`aba-${a.dataset.aba}`).hidden = !ativa;
    });
}));

Object.keys(ENTIDADES).forEach(listar);
carregarResumo();
carregarPedidos();