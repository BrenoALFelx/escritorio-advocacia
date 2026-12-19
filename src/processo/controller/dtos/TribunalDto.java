package processo.controller.dtos;

public class TribunalDto {

	private final String sigla;
	private final String descricao;
	private final String secao;

	public TribunalDto(String sigla, String descricao, String secao) {
		this.sigla = sigla;
		this.descricao = descricao;
		this.secao = secao;
	}

	public String getSigla() {
		return sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getSecao() {
		return secao;
	}

}
