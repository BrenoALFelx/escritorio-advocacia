package processo.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import processo.controller.dtos.AdvogadoDto;
import processo.controller.dtos.PessoaDto;
import processo.controller.dtos.PessoaFisicaDto;
import processo.controller.dtos.PessoaJuridicaDto;
import processo.exception.PessoaException;
import processo.model.Advogado;
import processo.model.Cnpj;
import processo.model.Cpf;
import processo.model.Email;
import processo.model.Pessoa;
import processo.model.PessoaFisica;
import processo.model.PessoaJuridica;
import processo.util.DocumentoUtil;

public class PessoaController implements Serializable {

	private static final long serialVersionUID = 6503445670822585279L;

	// chave: CPF ou CNPJ sem mascara (um mesmo cadastro serve para cliente e parte contraria)
	private Map<String, Pessoa> pessoas;

	public PessoaController() {
		pessoas = new TreeMap<>();
	}

	public void addPessoaFisica(PessoaFisicaDto pessoaFisicaDto) throws PessoaException {

		if (getPessoaByCadastroRF(pessoaFisicaDto.getCpf()) != null) {
			throw new PessoaException(
					"Pessoa com CPF informado já existente: " + pessoaFisicaDto.getCpf());
		}

		PessoaFisica pessoaFisica = new PessoaFisica(
				pessoaFisicaDto.getNome(),
				criarEmail(pessoaFisicaDto.getEmail()),
				pessoaFisicaDto.getTelefone(),
				new Cpf(pessoaFisicaDto.getCpf()));

		addPessoa(pessoaFisica);
	}

	public void addPessoaJuridica(PessoaJuridicaDto pessoaJuridicaDto) throws PessoaException {

		if (getPessoaByCadastroRF(pessoaJuridicaDto.getCnpj()) != null) {
			throw new PessoaException(
					"Pessoa com CNPJ informado já existente: " + pessoaJuridicaDto.getCnpj());
		}

		if (pessoaJuridicaDto.getCpfPreposto() == null || pessoaJuridicaDto.getCpfPreposto().isBlank()) {
			throw new PessoaException("CPF do preposto é obrigatório.");
		}

		PessoaFisica preposto = getPessoaFisicaByCpf(pessoaJuridicaDto.getCpfPreposto());

		if (preposto == null) {
			throw new PessoaException(
					"Preposto não cadastrado como pessoa física: " + pessoaJuridicaDto.getCpfPreposto());
		}

		PessoaJuridica pessoaJuridica = new PessoaJuridica(
				pessoaJuridicaDto.getNome(),
				criarEmail(pessoaJuridicaDto.getEmail()),
				pessoaJuridicaDto.getTelefone(),
				new Cnpj(pessoaJuridicaDto.getCnpj()),
				preposto);

		addPessoa(pessoaJuridica);
	}

	public void addAdvogado(AdvogadoDto advogadoDto) throws PessoaException {

		if (getPessoaByCadastroRF(advogadoDto.getCpf()) != null) {
			throw new PessoaException(
					"Pessoa com CPF informado já existente: " + advogadoDto.getCpf());
		}

		if (getAdvogadoByRegistro(advogadoDto.getRegistro()) != null) {
			throw new PessoaException(
					"Advogado com Registro informado já existente: " + advogadoDto.getRegistro());
		}

		Advogado advogado = new Advogado(
				advogadoDto.getNome(),
				criarEmail(advogadoDto.getEmail()),
				advogadoDto.getTelefone(),
				new Cpf(advogadoDto.getCpf()),
				advogadoDto.getRegistro());

		addPessoa(advogado);
	}

	public PessoaFisicaDto getPessoaFisicaDtoByCpf(String cpf) {

		PessoaFisica pessoaFisica = getPessoaFisicaByCpf(cpf);

		if (pessoaFisica == null) {
			return null;
		}

		return toPessoaFisicaDto(pessoaFisica);
	}

	public PessoaJuridicaDto getPessoaJuridicaDtoByCnpj(String cnpj) {

		PessoaJuridica pessoaJuridica = getPessoaJuridicaByCnpj(cnpj);

		if (pessoaJuridica == null) {
			return null;
		}

		return toPessoaJuridicaDto(pessoaJuridica);
	}

	public AdvogadoDto getAdvogadoDtoByCpf(String cpf) {

		Advogado advogado = getAdvogadoByCpf(cpf);

		if (advogado == null) {
			return null;
		}

		return toAdvogadoDto(advogado);
	}

	// todas as pessoas (fisicas e juridicas): usada para escolher cliente e parte contraria
	public List<PessoaDto> getPessoaDtoList() {

		List<PessoaDto> pessoaDtoList = new ArrayList<>();

		for (Pessoa pessoa : pessoas.values()) {

			if (pessoa instanceof Advogado) {
				pessoaDtoList.add(toAdvogadoDto((Advogado) pessoa));

			} else if (pessoa instanceof PessoaFisica) {
				pessoaDtoList.add(toPessoaFisicaDto((PessoaFisica) pessoa));

			} else if (pessoa instanceof PessoaJuridica) {
				pessoaDtoList.add(toPessoaJuridicaDto((PessoaJuridica) pessoa));
			}
		}

		return pessoaDtoList;
	}

	// advogado tambem e pessoa fisica (heranca), entao aparece nesta lista
	public List<PessoaFisicaDto> getPessoaFisicaDtoList() {

		List<PessoaFisicaDto> pessoaFisicaDtoList = new ArrayList<>();

		for (Pessoa pessoa : pessoas.values()) {
			if (pessoa instanceof PessoaFisica) {
				pessoaFisicaDtoList.add(toPessoaFisicaDto((PessoaFisica) pessoa));
			}
		}

		return pessoaFisicaDtoList;
	}

	public List<PessoaJuridicaDto> getPessoaJuridicaDtoList() {

		List<PessoaJuridicaDto> pessoaJuridicaDtoList = new ArrayList<>();

		for (Pessoa pessoa : pessoas.values()) {
			if (pessoa instanceof PessoaJuridica) {
				pessoaJuridicaDtoList.add(toPessoaJuridicaDto((PessoaJuridica) pessoa));
			}
		}

		return pessoaJuridicaDtoList;
	}

	public List<AdvogadoDto> getAdvogadoDtoList() {

		List<AdvogadoDto> advogadoDtoList = new ArrayList<>();

		for (Pessoa pessoa : pessoas.values()) {
			if (pessoa instanceof Advogado) {
				advogadoDtoList.add(toAdvogadoDto((Advogado) pessoa));
			}
		}

		return advogadoDtoList;
	}

	protected Pessoa getPessoaByCadastroRF(String cadastroRF) {
		return pessoas.get(DocumentoUtil.removerMascara(cadastroRF));
	}

	protected PessoaFisica getPessoaFisicaByCpf(String cpf) {

		Pessoa pessoa = getPessoaByCadastroRF(cpf);

		if (pessoa instanceof PessoaFisica) {
			return (PessoaFisica) pessoa;
		}

		return null;
	}

	protected PessoaJuridica getPessoaJuridicaByCnpj(String cnpj) {

		Pessoa pessoa = getPessoaByCadastroRF(cnpj);

		if (pessoa instanceof PessoaJuridica) {
			return (PessoaJuridica) pessoa;
		}

		return null;
	}

	protected Advogado getAdvogadoByCpf(String cpf) {

		Pessoa pessoa = getPessoaByCadastroRF(cpf);

		if (pessoa instanceof Advogado) {
			return (Advogado) pessoa;
		}

		return null;
	}

	protected Advogado getAdvogadoByRegistro(String registro) {

		if (registro == null) {
			return null;
		}

		for (Pessoa pessoa : pessoas.values()) {
			if (pessoa instanceof Advogado && ((Advogado) pessoa).getRegistro().equalsIgnoreCase(registro.trim())) {
				return (Advogado) pessoa;
			}
		}

		return null;
	}

	private void addPessoa(Pessoa pessoa) {

		// getCadastroRF() devolve CPF ou CNPJ conforme a subclasse (polimorfismo)
		pessoas.put(DocumentoUtil.removerMascara(pessoa.getCadastroRF()), pessoa);

		MainController.save();
	}

	// converte o objeto do model em DTO para a view

	private PessoaFisicaDto toPessoaFisicaDto(PessoaFisica pessoaFisica) {
		return new PessoaFisicaDto(
				pessoaFisica.getNome(),
				emailToString(pessoaFisica.getEmail()),
				pessoaFisica.getTelefone(),
				pessoaFisica.getCadastroRF());
	}

	private PessoaJuridicaDto toPessoaJuridicaDto(PessoaJuridica pessoaJuridica) {
		return new PessoaJuridicaDto(
				pessoaJuridica.getNome(),
				emailToString(pessoaJuridica.getEmail()),
				pessoaJuridica.getTelefone(),
				pessoaJuridica.getCadastroRF(),
				pessoaJuridica.getPreposto().getCadastroRF());
	}

	private AdvogadoDto toAdvogadoDto(Advogado advogado) {
		return new AdvogadoDto(
				advogado.getNome(),
				emailToString(advogado.getEmail()),
				advogado.getTelefone(),
				advogado.getCadastroRF(),
				advogado.getRegistro());
	}

	// e-mail nao e obrigatorio, mas se for informado precisa ser valido
	private Email criarEmail(String email) throws PessoaException {

		if (email == null || email.isBlank()) {
			return null;
		}

		return new Email(email);
	}

	private String emailToString(Email email) {

		if (email == null) {
			return "";
		}

		return email.toString();
	}

}
