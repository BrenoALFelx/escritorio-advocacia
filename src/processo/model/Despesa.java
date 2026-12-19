package processo.model;

import java.io.Serializable;
import java.time.LocalDate;

import processo.exception.DespesaException;
import processo.util.DataUtil;

public class Despesa implements Serializable {

	private static final long serialVersionUID = 5506450201986205035L;

	private final LocalDate data;
	private final String descricao;
	private final double valor;

	public Despesa(LocalDate data, String descricao, double valor) throws DespesaException {

		if (data == null) {
			throw new DespesaException("Data é obrigatória.");
		}

		if (descricao == null || descricao.isBlank()) {
			throw new DespesaException("Descrição é obrigatória.");
		}

		// NaN e infinito passam no Double.parseDouble, mas nao sao valores validos
		if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
			throw new DespesaException("Valor deve ser maior que zero.");
		}

		this.data = data;
		this.descricao = descricao;
		this.valor = valor;
	}

	public LocalDate getData() {
		return data;
	}

	public String getDescricao() {
		return descricao;
	}

	public double getValor() {
		return valor;
	}

	@Override
	public String toString() {
		return DataUtil.format(data) + " - " + descricao + " - " + String.format("R$ %.2f", valor);
	}

}
