package processo.controller.dtos;

import java.time.LocalDate;

public class HonorariosDto {

	private final String numeroProcesso;
	private final LocalDate data;
	private final String cpfAdvogado;
	private final double valor;

	public HonorariosDto(String numeroProcesso, LocalDate data, String cpfAdvogado, double valor) {
		this.numeroProcesso = numeroProcesso;
		this.data = data;
		this.cpfAdvogado = cpfAdvogado;
		this.valor = valor;
	}

	public String getNumeroProcesso() {
		return numeroProcesso;
	}

	public LocalDate getData() {
		return data;
	}

	public String getCpfAdvogado() {
		return cpfAdvogado;
	}

	public double getValor() {
		return valor;
	}

}
