// Carrinho e pedidos do cliente (depende de common.js)
const $ = (id) => document.getElementById(id);
let bebidas = [];

function avisar(texto, erro = false) {
    const el = $('aviso');
    el.textContent = texto;
    el.className = erro ? 'aviso aviso--erro' : 'aviso';
    el.hidden = false;
}

// Só o que ainda existe e está à venda; o preço mostrado é o do servidor
const itensDoCarrinho = () => Object.entries(carrinho.obter())
    .map(([id, quantidade]) => ({ bebida: bebidas.find((b) => b.id === Number(id)), quantidade }))
    .filter((i) => i.bebida?.preco != null);

function desenhar() {
    const itens = itensDoCarrinho();
    $('form-pedido').hidden = !itens.length;
    if (!itens.length) {
        $('carrinho').innerHTML = '<p class="msg">Seu carrinho está vazio. <a href="index.html#bebidas">Ver bebidas</a></p>';
        return;
    }
    const total = itens.reduce((soma, i) => soma + i.bebida.preco * i.quantidade, 0);
    $('carrinho').innerHTML = `<div class="rolagem"><table class="tabela empilhada">
        <thead><tr><th>Bebida</th><th>Preço</th><th>Quantidade</th><th>Subtotal</th><th><span class="sr-only">Ações</span></th></tr></thead>
        <tbody>${itens.map(({ bebida: b, quantidade }) => `<tr>
            <td data-th="Bebida">${esc(b.nome)}</td>
            <td data-th="Preço">${formatarPreco(b.preco)}</td>
            <td data-th="Quantidade"><input type="number" class="qtd" min="1" max="99" value="${quantidade}" data-id="${b.id}" aria-label="Quantidade de ${esc(b.nome)}"></td>
            <td data-th="Subtotal">${formatarPreco(b.preco * quantidade)}</td>
            <td><button type="button" class="btn btn--ghost btn--pequeno" data-remover="${b.id}">Remover</button></td>
        </tr>`).join('')}</tbody>
    </table></div>
    <p class="total">Total: <strong>${formatarPreco(total)}</strong></p>`;
}

async function carregarPedidos() {
    if (!sessao.obter()) return;
    try {
        const pedidos = await api('/minha-conta/pedidos');
        $('meus-pedidos').hidden = !pedidos.length;
        $('lista-pedidos').innerHTML = tabelaPedidos(pedidos);
    } catch { /* sessão expirada: o pedido pede login de novo */ }
}

$('carrinho').addEventListener('change', (ev) => {
    if (!ev.target.dataset.id) return;
    carrinho.definir(ev.target.dataset.id, Math.min(99, Math.max(1, Math.round(Number(ev.target.value)) || 1)));
    desenhar();
});

$('carrinho').addEventListener('click', (ev) => {
    const id = ev.target.dataset.remover;
    if (!id) return;
    carrinho.definir(id, 0);
    desenhar();
});

$('form-pedido').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    if (!sessao.obter()) {
        location.href = 'login.html';
        return;
    }
    const botao = ev.target.querySelector('[type=submit]');
    botao.disabled = true;
    try {
        const pedido = await api('/minha-conta/pedidos', {
            method: 'POST',
            body: {
                itens: itensDoCarrinho().map((i) => ({ bebidaId: i.bebida.id, quantidade: i.quantidade })),
                maiorDeIdade: ev.target.maiorDeIdade.checked,
            },
        });
        carrinho.limpar();
        ev.target.reset();
        desenhar();
        avisar(`Pedido nº ${pedido.id} registrado: ${formatarPreco(pedido.total)}.`);
        carregarPedidos();
    } catch (err) {
        if (err.status === 401) location.href = 'login.html';
        else avisar(err.message, true);
    } finally {
        botao.disabled = false;
    }
});

(async () => {
    try {
        bebidas = await api('/bebidas');
        desenhar();
    } catch (err) {
        $('carrinho').innerHTML = `<p class="msg msg--erro">Não foi possível carregar (${esc(err.message)}).</p>`;
    }
    carregarPedidos();
})();
