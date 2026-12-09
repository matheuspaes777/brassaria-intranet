// Funções compartilhadas: chamada da API, sessão e formatação
const API = '/api';

// Escapa texto vindo da API antes de inserir no HTML (evita XSS)
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// "2026-12-18" -> "18/12/2026" sem passar por fuso horário
const formatarData = (iso) => iso ? iso.split('-').reverse().join('/') : '';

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
    location.href = 'index.html';
}
