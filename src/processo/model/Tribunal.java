package processo.model;

import java.io.Serializable;

import processo.exception.TribunalException;

public class Tribunal implements Serializable {

	private static final long serialVersionUID = 1764192970490074547L;
	
	private final String sigla;
	private final String descricao;
	private final String secao;

	public Tribunal(String sigla, String descricao, String secao) throws TribunalException {
		
		if (sigla == null || sigla.isBlank()) {
			throw new TribunalException("Sigla é obrigatória.");
		}
		
		if (descricao == null || descricao.isBlank()) {
			throw new TribunalException("Descrição é obrigatória.");
		}
		
		if (secao == null || secao.isBlank()) {
			throw new TribunalException("Seção é obrigatória.");
		}
		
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

	@Override
	public String toString() {
		return sigla + " - " + descricao + " - " + secao;
	}
	
}
