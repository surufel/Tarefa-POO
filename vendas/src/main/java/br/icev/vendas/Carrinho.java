package br.icev.vendas;

import br.icev.vendas.excecoes.QuantidadeInvalidaException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class Carrinho {

    private static class Item {
        Produto produto;
        int quantidade;

        Item(Produto produto, int quantidade) {
            this.produto = produto;
            this.quantidade = quantidade;
        }
    }

    private Map<String, Item> itens = new HashMap<>();

    public void adicionar(Produto produto, int quantidade) throws QuantidadeInvalidaException {
        if (quantidade <= 0) {
            throw new QuantidadeInvalidaException("Quantidade inválida");
        }

        String codigo = produto.getCodigo();
        Item existente = itens.get(codigo);

        if (existente == null) {
            itens.put(codigo, new Item(produto, quantidade));
        } else {
            existente.quantidade += quantidade;
        }
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Item item : itens.values()) {
            subtotal = subtotal.add(
                    item.produto.getPrecoUnitario()
                            .multiply(BigDecimal.valueOf(item.quantidade))
            );
        }

        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalCom(PoliticaDesconto politica) {
        BigDecimal subtotal = getSubtotal();
        BigDecimal resultado = politica.aplicar(subtotal);

        if (resultado.compareTo(BigDecimal.ZERO) < 0) {
            return new BigDecimal("0.00");
        }

        return resultado.setScale(2, RoundingMode.HALF_UP);
    }

    public int getTotalItens() {
        return itens.values().stream().mapToInt(i -> i.quantidade).sum();
    }
}
