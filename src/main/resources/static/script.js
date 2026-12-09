// Página inicial (depende de common.js)
const $ = (id) => document.getElementById(id);
let bebidas = [];
let filtro = 'todas';
let conta = { favoritas: [], eventos: [] };

function imagem(url, alt) {
    return `<div class="card__foto">${url
        ? `<img class="card__img" src="${esc(url)}" alt="${esc(alt)}" loading="lazy">`
        : '<div class="card__img card__img--vazia" aria-hidden="true">Brassaria</div>'}</div>`;
}

function cardEvento(e) {
    const inscrito = conta.eventos.includes(e.id);
    return `<article class="card">
        ${imagem(e.imagemUrl, e.titulo)}
        <div class="card__corpo">
            <span class="card__meta">${formatarData(e.dataEvento)}</span>
            <h3>${esc(e.titulo)}</h3>
            <p>${esc(e.descricao)}</p>
            <button type="button" class="btn card__acao ${inscrito ? 'btn--ok' : ''}" data-evento="${e.id}" aria-pressed="${inscrito}">
                ${inscrito ? '✓ Inscrito (cancelar)' : 'Quero participar'}
            </button>
        </div>
    </article>`;
}

function cardBebida(b) {
    const favorita = conta.favoritas.includes(b.id);
    const teor = b.teorAlcoolico === 0 ? ' <span class="etiqueta">Sem álcool</span>'
        : b.teorAlcoolico != null ? ` · ${b.teorAlcoolico}% álcool` : '';
    return `<article class="card">
        ${imagem(b.imagemUrl, b.nome)}
        <div class="card__corpo">
            <span class="card__meta">${esc(b.tipo)}${teor}</span>
            <h3>${esc(b.nome)}</h3>
            <p>${esc(b.descricao)}</p>
            ${b.preco != null ? `<p class="preco">${formatarPreco(b.preco)}</p>
            <button type="button" class="btn btn--pequeno card__acao" data-comprar="${b.id}">Adicionar ao carrinho</button>` : ''}
            <button type="button" class="favorito" data-bebida="${b.id}" aria-pressed="${favorita}"
                    aria-label="${favorita ? 'Remover dos' : 'Adicionar aos'} favoritos: ${esc(b.nome)}">${favorita ? '♥ Favorita' : '♡ Favoritar'}</button>
        </div>
    </article>`;
}

function cardInstitucional(i) {
    const corpo = i.chave === 'valores'
        ? `<ul>${i.texto.split('|').map((t) => `<li>${esc(t)}</li>`).join('')}</ul>`
        : `<p>${esc(i.texto)}</p>`;
    return `<article class="pilar"><h3>${esc(i.titulo)}</h3>${corpo}</article>`;
}

function renderLista(el, itens, card, vazio) {
    el.innerHTML = itens.length ? itens.map(card).join('') : `<p class="msg">${vazio}</p>`;
}

const erroNa = (el, err) =>
    (el.innerHTML = `<p class="msg msg--erro">Não foi possível carregar (${esc(err.message)}).</p>`);

function avisar(texto) {
    const el = $('aviso');
    el.textContent = texto;
    el.hidden = false;
    clearTimeout(avisar.t);
    avisar.t = setTimeout(() => (el.hidden = true), 3500);
}

function montarConta() {
    const s = sessao.obter();
    $('conta').innerHTML = s
        ? `<span class="conta__nome">Olá, ${esc(s.nome.split(' ')[0])}</span>
           ${s.perfil === 'ADMIN' ? '<a href="admin.html">Painel</a>' : ''}
           <button type="button" class="btn btn--ghost btn--pequeno" id="btn-sair">Sair</button>`
        : '<a href="login.html" class="btn btn--ghost btn--pequeno">Entrar</a>';
    if (s) $('btn-sair').addEventListener('click', sair);
    document.querySelector('[data-filtro="favoritas"]').hidden = !s;
}

let ultimosEventos = [];

function desenhar() {
    renderLista($('lista-eventos'), ultimosEventos, cardEvento, 'Nenhum evento cadastrado.');
    const filtradas = bebidas.filter((b) => ({
        todas: true,
        alcool: b.teorAlcoolico > 0,
        zero: b.teorAlcoolico === 0,
        favoritas: conta.favoritas.includes(b.id),
    })[filtro]);
    renderLista($('lista-bebidas'), filtradas, cardBebida, 'Nenhuma bebida neste filtro.');
}

async function carregarCatalogo() {
    if (sessao.obter()) {
        try { conta = await api('/minha-conta'); } catch { montarConta(); /* sessão expirada */ }
    }
    try {
        [ultimosEventos, bebidas] = await Promise.all([api('/eventos/ultimos'), api('/bebidas')]);
        desenhar();
    } catch (err) {
        erroNa($('lista-eventos'), err);
        erroNa($('lista-bebidas'), err);
    }
}

async function carregarInstitucional() {
    try {
        const itens = await api('/institucional');
        const destaque = itens.find((i) => i.chave === 'destaque');
        if (destaque) {
            $('destaque-titulo').textContent = destaque.titulo;
            $('destaque-texto').textContent = destaque.texto;
        }
        renderLista($('institucional'), itens.filter((i) => i.chave !== 'destaque'), cardInstitucional, 'Conteúdo indisponível.');
    } catch (err) {
        $('destaque-texto').textContent = '';
        erroNa($('institucional'), err);
    }
}

// Favoritar e participar: um único listener para todos os cards
async function alternar(tipo, id) {
    if (!sessao.obter()) {
        location.href = 'login.html';
        return;
    }
    const lista = conta[tipo];
    const marcado = lista.includes(id);
    try {
        await api(`/minha-conta/${tipo}/${id}`, { method: marcado ? 'DELETE' : 'PUT' });
        conta[tipo] = marcado ? lista.filter((x) => x !== id) : [...lista, id];
        desenhar();
        document.querySelectorAll(`[data-${tipo === 'eventos' ? 'evento' : 'bebida'}="${id}"]`)
            .forEach((b) => b.focus({ preventScroll: true }));
        if (!$('resultados').hidden) pesquisar();
        avisar(tipo === 'eventos'
            ? (marcado ? 'Inscrição cancelada.' : 'Inscrição confirmada!')
            : (marcado ? 'Removida dos favoritos.' : 'Adicionada aos favoritos.'));
    } catch (err) {
        if (err.status === 401) location.href = 'login.html';
        else avisar(err.message);
    }
}

document.querySelector('main').addEventListener('click', (ev) => {
    const botao = ev.target.closest('button');
    if (!botao) return;
    if (botao.dataset.comprar) {
        carrinho.adicionar(botao.dataset.comprar);
        contarCarrinho();
        avisar('Adicionada ao carrinho.');
    }
    if (botao.dataset.evento) alternar('eventos', Number(botao.dataset.evento));
    if (botao.dataset.bebida) alternar('favoritas', Number(botao.dataset.bebida));
    if (botao.dataset.filtro) {
        filtro = botao.dataset.filtro;
        document.querySelectorAll('[data-filtro]').forEach((b) => {
            b.classList.toggle('ativa', b === botao);
            b.setAttribute('aria-pressed', b === botao);
        });
        desenhar();
    }
});

// Pesquisa
async function pesquisar() {
    const q = $('busca').value.trim();
    if (!q) return limparBusca();
    $('resultados').hidden = false;
    const el = $('resultados-conteudo');
    try {
        const r = await api(`/pesquisa?q=${encodeURIComponent(q)}`);
        el.innerHTML = !r.bebidas.length && !r.eventos.length
            ? `<p class="msg">Nada encontrado para "${esc(q)}".</p>`
            : `<h3 class="subtitulo">Bebidas (${r.bebidas.length})</h3>
               <div class="grade">${r.bebidas.map(cardBebida).join('') || '<p class="msg">Nenhuma bebida.</p>'}</div>
               <h3 class="subtitulo">Eventos (${r.eventos.length})</h3>
               <div class="grade">${r.eventos.map(cardEvento).join('') || '<p class="msg">Nenhum evento.</p>'}</div>`;
    } catch (err) {
        erroNa(el, err);
    }
}

function limparBusca() {
    $('busca').value = '';
    $('resultados').hidden = true;
    $('resultados-conteudo').innerHTML = '';
}

$('form-busca').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    await pesquisar();
    if (!$('resultados').hidden) $('resultados').scrollIntoView({ behavior: 'smooth' });
});
$('limpar-busca').addEventListener('click', limparBusca);

function contarCarrinho() {
    const n = carrinho.total();
    $('link-carrinho').textContent = n ? `Carrinho (${n})` : 'Carrinho';
}
// voltar do carrinho pelo botão do navegador também atualiza o número
addEventListener('pageshow', contarCarrinho);

montarConta();
carregarCatalogo();
carregarInstitucional();
