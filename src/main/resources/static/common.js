// Funções compartilhadas: chamada da API, sessão e formatação
const API = '/api';

// Escapa texto vindo da API antes de inserir no HTML (evita XSS)
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// "2026-12-18" -> "18/12/2026" sem passar por fuso horário
const formatarData = (iso) => iso ? iso.split('-').reverse().join('/') : '';

const formatarPreco = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

// Carrinho: { idDaBebida: quantidade }, guardado só no navegador até virar pedido
const carrinho = {
    obter: () => JSON.parse(sessionStorage.getItem('carrinho') || '{}'),
    definir(id, quantidade) {
        const itens = this.obter();
        if (quantidade > 0) itens[id] = quantidade; else delete itens[id];
        sessionStorage.setItem('carrinho', JSON.stringify(itens));
    },
    adicionar(id) { this.definir(id, Math.min(99, (this.obter()[id] || 0) + 1)); },
    total() { return Object.values(this.obter()).reduce((a, b) => a + b, 0); },
    limpar: () => sessionStorage.removeItem('carrinho'),
};

// Usada na tela do cliente e no painel (o painel mostra também quem comprou)
function tabelaPedidos(pedidos, comCliente = false) {
    return `<div class="rolagem"><table class="tabela empilhada">
        <thead><tr><th>Pedido</th><th>Data</th>${comCliente ? '<th>Cliente</th>' : ''}<th>Itens</th><th>Total</th></tr></thead>
        <tbody>${pedidos.map((p) => `<tr>
            <td data-th="Pedido">nº ${p.id}</td>
            <td data-th="Data">${formatarData(p.criadoEm.slice(0, 10))}</td>
            ${comCliente ? `<td data-th="Cliente">${esc(p.cliente)}</td>` : ''}
            <td data-th="Itens">${p.itens.map((i) => `${i.quantidade}× ${esc(i.bebida)}`).join(', ')}</td>
            <td data-th="Total">${formatarPreco(p.total)}</td>
        </tr>`).join('')}</tbody>
    </table></div>`;
}

const sessao = {
    obter: () => JSON.parse(sessionStorage.getItem('sessao') || 'null'),
    salvar: (dados) => sessionStorage.setItem('sessao', JSON.stringify(dados)),
    limpar: () => sessionStorage.removeItem('sessao'),
};

async function api(path, { method = 'GET', body } = {}) {
    const headers = {};
    const atual = sessao.obter();
    if (atual) headers.Authorization = `Bearer ${atual.token}`;
    if (body && !(body instanceof FormData)) {
        headers['Content-Type'] = 'application/json';
        body = JSON.stringify(body);
    }
    const res = await fetch(API + path, { method, headers, body });
    if (!res.ok) {
        let mensagem = `Erro ${res.status}`;
        try {
            const erro = await res.json();
            mensagem = erro.mensagem || erro.message || mensagem;
        } catch { /* resposta sem JSON */ }
        if (res.status === 401 && atual) sessao.limpar();
        throw Object.assign(new Error(mensagem), { status: res.status });
    }
    const texto = await res.text();
    return texto ? JSON.parse(texto) : null;
}

async function sair() {
    try { await api('/auth/logout', { method: 'POST' }); } catch { /* sai mesmo sem servidor */ }
    sessao.limpar();
    carrinho.limpar();
    location.href = 'index.html';
}
