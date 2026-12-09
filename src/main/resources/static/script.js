const API = '/api';

// Escapa texto vindo da API antes de inserir no HTML (evita XSS)
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// "2026-12-18" -> "18/12/2026" sem passar por fuso horário
const formatarData = (iso) => iso ? iso.split('-').reverse().join('/') : '';

async function getJSON(url) {
    const res = await fetch(url);
    if (!res.ok) throw new Error(`Erro ${res.status}`);
    return res.json();
}

function imagem(url, alt, icone) {
    return url
        ? `<img class="card__img" src="${esc(url)}" alt="${esc(alt)}" loading="lazy">`
        : `<div class="card__img card__img--vazia" aria-hidden="true">${icone}</div>`;
}

function cardEvento(e) {
    return `<article class="card">
        ${imagem(e.imagemUrl, e.titulo, '🎉')}
        <div class="card__corpo">
            <span class="card__meta">${formatarData(e.dataEvento)}</span>
            <h3>${esc(e.titulo)}</h3>
            <p>${esc(e.descricao)}</p>
        </div>
    </article>`;
}

function cardBebida(b) {
    const teor = b.teorAlcoolico === 0 ? ' <span class="etiqueta">Sem álcool</span>'
        : b.teorAlcoolico != null ? ` · ${b.teorAlcoolico}% álcool` : '';
    return `<article class="card">
        ${imagem(b.imagemUrl, b.nome, '🍺')}
        <div class="card__corpo">
            <span class="card__meta">${esc(b.tipo)}${teor}</span>
            <h3>${esc(b.nome)}</h3>
            <p>${esc(b.descricao)}</p>
        </div>
    </article>`;
}

function renderLista(el, itens, card, vazio) {
    el.innerHTML = itens.length ? itens.map(card).join('') : `<p class="msg">${vazio}</p>`;
}

async function carregar(el, url, card, vazio) {
    try {
        renderLista(el, await getJSON(url), card, vazio);
    } catch (err) {
        el.innerHTML = `<p class="msg msg--erro">Não foi possível carregar (${esc(err.message)}).</p>`;
    }
}

// Pesquisa
const formBusca = document.getElementById('form-busca');
const inputBusca = document.getElementById('busca');
const secaoResultados = document.getElementById('resultados');
const conteudoResultados = document.getElementById('resultados-conteudo');

formBusca.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const q = inputBusca.value.trim();
    if (!q) return limparBusca();

    secaoResultados.hidden = false;
    conteudoResultados.innerHTML = '<p class="msg">Buscando...</p>';
    try {
        const { bebidas, eventos } = await getJSON(`${API}/pesquisa?q=${encodeURIComponent(q)}`);
        if (!bebidas.length && !eventos.length) {
            conteudoResultados.innerHTML = `<p class="msg">Nada encontrado para "${esc(q)}".</p>`;
        } else {
            conteudoResultados.innerHTML = `
                <h3 class="subtitulo">Bebidas (${bebidas.length})</h3>
                <div class="grade">${bebidas.map(cardBebida).join('') || '<p class="msg">Nenhuma bebida.</p>'}</div>
                <h3 class="subtitulo">Eventos (${eventos.length})</h3>
                <div class="grade">${eventos.map(cardEvento).join('') || '<p class="msg">Nenhum evento.</p>'}</div>`;
        }
    } catch (err) {
        conteudoResultados.innerHTML = `<p class="msg msg--erro">Erro na pesquisa (${esc(err.message)}).</p>`;
    }
    secaoResultados.scrollIntoView({ behavior: 'smooth' });
});

function limparBusca() {
    inputBusca.value = '';
    secaoResultados.hidden = true;
    conteudoResultados.innerHTML = '';
}
document.getElementById('limpar-busca').addEventListener('click', limparBusca);

// Home
carregar(document.getElementById('lista-eventos'), `${API}/eventos/ultimos`, cardEvento, 'Nenhum evento cadastrado.');
carregar(document.getElementById('lista-bebidas'), `${API}/bebidas`, cardBebida, 'Nenhuma bebida cadastrada.');

// Missão, Visão e Valores: textos vêm do back-end
function cardInstitucional(i) {
    const corpo = i.chave === 'valores'
        ? `<ul>${i.texto.split('|').map((t) => `<li>${esc(t)}</li>`).join('')}</ul>`
        : `<p>${esc(i.texto)}</p>`;
    return `<article class="pilar"><h3>${esc(i.titulo)}</h3>${corpo}</article>`;
}
(async function carregarInstitucional() {
    const grade = document.getElementById('institucional');
    try {
        const itens = await getJSON(`${API}/institucional`);
        const destaque = itens.find((i) => i.chave === 'destaque');
        if (destaque) {
            document.getElementById('destaque-titulo').textContent = destaque.titulo;
            document.getElementById('destaque-texto').textContent = destaque.texto;
        }
        renderLista(grade, itens.filter((i) => i.chave !== 'destaque'), cardInstitucional, 'Conteúdo indisponível.');
    } catch (err) {
        document.getElementById('destaque-texto').textContent = '';
        grade.innerHTML = `<p class="msg msg--erro">Não foi possível carregar (${esc(err.message)}).</p>`;
    }
})();
