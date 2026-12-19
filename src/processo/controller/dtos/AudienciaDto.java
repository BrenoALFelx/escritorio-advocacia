package processo.controller.dtos;

import java.time.LocalDate;

public class AudienciaDto {

	private final String numeroProcesso;
	private final LocalDate data;
	private final String recomendacao;
	private final String cpfAdvogado;

	public AudienciaDto(String numeroProcesso, LocalDate data, String recomendacao, String cpfAdvogado) {
		this.numeroProcesso = numeroProcesso;
		this.data = data;
		this.recomendacao = recomendacao;
		this.cpfAdvogado = cpfAdvogado;
	}

	public String getNumeroProcesso() {
		return numeroProcesso;
	}

	public LocalDate getData() {
		return data;
	}

	public String getRecomendacao() {
		return recomendacao;
	}

	public String getCpfAdvogado() {
		return cpfAdvogado;
	}

}
