package processo.model;

import java.io.Serializable;
import java.time.LocalDate;

import processo.exception.AudienciaException;
import processo.util.DataUtil;

public class Audiencia implements Serializable {

	private static final long serialVersionUID = -6778766106243293317L;

	private final LocalDate data;
	private final String recomendacao;

	private final Advogado advogado;

	public Audiencia(LocalDate data, String recomendacao, Advogado advogado) throws AudienciaException {

		if (data == null) {
			throw new AudienciaException("Data é obrigatória.");
		}

		if (recomendacao == null || recomendacao.isBlank()) {
			throw new AudienciaException("Recomendação é obrigatória.");
		}

		if (advogado == null) {
			throw new AudienciaException("Advogado é obrigatório.");
		}

		this.data = data;
		this.recomendacao = recomendacao;
		this.advogado = advogado;
	}

	public LocalDate getData() {
		return data;
	}

	public String getRecomendacao() {
		return recomendacao;
	}

	public Advogado getAdvogado() {
		return advogado;
	}

	@Override
	public String toString() {
		return DataUtil.format(data) + " - " + advogado.getNome() + " (OAB " + advogado.getRegistro() + ")"
				+ " - " + recomendacao;
	}

}
