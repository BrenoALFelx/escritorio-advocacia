package processo.controller.dtos;

import java.time.LocalDate;

public class DespesaDto {

	private final String numeroProcesso;
	private final LocalDate data;
	private final String descricao;
	private final double valor;

	public DespesaDto(String numeroProcesso, LocalDate data, String descricao, double valor) {
		this.numeroProcesso = numeroProcesso;
		this.data = data;
		this.descricao = descricao;
		this.valor = valor;
	}

	public String getNumeroProcesso() {
		return numeroProcesso;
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

}
