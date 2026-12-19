package processo.controller.dtos;

import java.time.LocalDate;

import processo.model.EFaseProcesso;

public class ProcessoDto {

	private final String numero;
	private final LocalDate dataAbertura;
	private final EFaseProcesso fase;

	private final String siglaTribunal;
	private final String cadastroCliente;			// CPF ou CNPJ
	private final String cadastroParteContraria;	// CPF ou CNPJ

	public ProcessoDto(String numero, LocalDate dataAbertura, EFaseProcesso fase, String siglaTribunal,
			String cadastroCliente, String cadastroParteContraria) {
		this.numero = numero;
		this.dataAbertura = dataAbertura;
		this.fase = fase;
		this.siglaTribunal = siglaTribunal;
		this.cadastroCliente = cadastroCliente;
		this.cadastroParteContraria = cadastroParteContraria;
	}

	public String getNumero() {
		return numero;
	}

	public LocalDate getDataAbertura() {
		return dataAbertura;
	}

	public EFaseProcesso getFase() {
		return fase;
	}

	public String getSiglaTribunal() {
		return siglaTribunal;
	}

	public String getCadastroCliente() {
		return cadastroCliente;
	}

	public String getCadastroParteContraria() {
		return cadastroParteContraria;
	}

}
