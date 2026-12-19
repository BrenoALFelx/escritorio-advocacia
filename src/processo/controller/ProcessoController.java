package processo.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import processo.controller.dtos.AudienciaDto;
import processo.controller.dtos.DespesaDto;
import processo.controller.dtos.HonorariosDto;
import processo.controller.dtos.ProcessoDto;
import processo.exception.ProcessoException;
import processo.model.Advogado;
import processo.model.EFaseProcesso;
import processo.model.Pessoa;
import processo.model.Processo;
import processo.model.Tribunal;

public class ProcessoController implements Serializable {

	private static final long serialVersionUID = -5252687870262877261L;

	private Map<String, Processo> processos;

	public ProcessoController() {
		processos = new TreeMap<>();
	}

	public void addProcesso(ProcessoDto processoDto) throws ProcessoException {

		if (getProcessoByNumero(processoDto.getNumero()) != null) {
			throw new ProcessoException(
					"Processo com Número informado já existente: " + processoDto.getNumero());
		}

		if (vazio(processoDto.getSiglaTribunal())) {
			throw new ProcessoException("Tribunal é obrigatório.");
		}

		if (vazio(processoDto.getCadastroCliente())) {
			throw new ProcessoException("Cliente é obrigatório.");
		}

		if (vazio(processoDto.getCadastroParteContraria())) {
			throw new ProcessoException("Parte contrária é obrigatória.");
		}

		// busca os objetos nos outros controllers (metodos protected, mesmo pacote)
		Tribunal tribunal = MainController.getTribunalController().getTribunalBySigla(processoDto.getSiglaTribunal());

		if (tribunal == null) {
			throw new ProcessoException("Tribunal não cadastrado: " + processoDto.getSiglaTribunal());
		}

		Pessoa cliente = MainController.getPessoaController().getPessoaByCadastroRF(processoDto.getCadastroCliente());

		if (cliente == null) {
			throw new ProcessoException("Cliente não cadastrado: " + processoDto.getCadastroCliente());
		}

		Pessoa parteContraria = MainController.getPessoaController()
				.getPessoaByCadastroRF(processoDto.getCadastroParteContraria());

		if (parteContraria == null) {
			throw new ProcessoException(
					"Parte contrária não cadastrada: " + processoDto.getCadastroParteContraria());
		}

		Processo processo = new Processo(
				processoDto.getNumero(),
				processoDto.getDataAbertura(),
				processoDto.getFase(),
				tribunal,
				cliente,
				parteContraria);

		processos.put(processo.getNumero(), processo);

		MainController.save();
	}

	public void alterarFase(String numero, EFaseProcesso fase) throws ProcessoException {

		Processo processo = getProcessoExistente(numero);

		processo.setFase(fase);

		MainController.save();
	}

	public void addAudiencia(AudienciaDto audienciaDto) throws ProcessoException {

		Processo processo = getProcessoExistente(audienciaDto.getNumeroProcesso());

		if (vazio(audienciaDto.getCpfAdvogado())) {
			throw new ProcessoException("Advogado é obrigatório.");
		}

		Advogado advogado = MainController.getPessoaController().getAdvogadoByCpf(audienciaDto.getCpfAdvogado());

		if (advogado == null) {
			throw new ProcessoException("Advogado não cadastrado: " + audienciaDto.getCpfAdvogado());
		}

		processo.addAudiencia(audienciaDto.getData(), audienciaDto.getRecomendacao(), advogado);

		MainController.save();
	}

	public void addCusta(DespesaDto despesaDto) throws ProcessoException {

		Processo processo = getProcessoExistente(despesaDto.getNumeroProcesso());

		processo.addCusta(despesaDto.getData(), despesaDto.getDescricao(), despesaDto.getValor());

		MainController.save();
	}

	public void addHonorarios(HonorariosDto honorariosDto) throws ProcessoException {

		Processo processo = getProcessoExistente(honorariosDto.getNumeroProcesso());

		if (vazio(honorariosDto.getCpfAdvogado())) {
			throw new ProcessoException("Advogado é obrigatório.");
		}

		Advogado advogado = MainController.getPessoaController().getAdvogadoByCpf(honorariosDto.getCpfAdvogado());

		if (advogado == null) {
			throw new ProcessoException("Advogado não cadastrado: " + honorariosDto.getCpfAdvogado());
		}

		processo.addHonorarios(honorariosDto.getData(), advogado, honorariosDto.getValor());

		MainController.save();
	}

	public ProcessoDto getProcessoDtoByNumero(String numero) {

		Processo processo = getProcessoByNumero(numero);

		if (processo == null) {
			return null;
		}

		return new ProcessoDto(
				processo.getNumero(),
				processo.getDataAbertura(),
				processo.getFase(),
				processo.getTribunal().getSigla(),
				processo.getCliente().getCadastroRF(),
				processo.getParteContraria().getCadastroRF());
	}

	public List<ProcessoDto> getProcessoDtoList() {

		List<ProcessoDto> processoDtoList = new ArrayList<>();

		for (Processo processo : processos.values()) {
			processoDtoList.add(
					new ProcessoDto(
							processo.getNumero(),
							processo.getDataAbertura(),
							processo.getFase(),
							processo.getTribunal().getSigla(),
							processo.getCliente().getCadastroRF(),
							processo.getParteContraria().getCadastroRF()
					)
			);
		}

		return processoDtoList;
	}

	public List<String> getAudiencias(String numero) throws ProcessoException {
		return getProcessoExistente(numero).getAudiencias();
	}

	public List<String> getCustas(String numero) throws ProcessoException {
		return getProcessoExistente(numero).getCustas();
	}

	public double getTotalCustas(String numero) throws ProcessoException {
		return getProcessoExistente(numero).getTotalCustas();
	}

	// historico completo: identificacao do processo, audiencias, custas e total
	public List<String> getHistorico(String numero) throws ProcessoException {

		Processo processo = getProcessoExistente(numero);

		List<String> lista = new ArrayList<>();

		lista.add(processo.toString());

		lista.add("");
		lista.add("Audiências:");

		for (String audiencia : processo.getAudiencias())
			lista.add("  " + audiencia);

		lista.add("");
		lista.add("Custas:");

		for (String custa : processo.getCustas())
			lista.add("  " + custa);

		lista.add("");
		lista.add(String.format("Total das custas: R$ %.2f", processo.getTotalCustas()));

		return lista;
	}

	protected Processo getProcessoByNumero(String numero) {

		if (numero == null) {
			return null;
		}

		return processos.get(numero.trim());
	}

	private Processo getProcessoExistente(String numero) throws ProcessoException {

		if (vazio(numero)) {
			throw new ProcessoException("Processo é obrigatório.");
		}

		Processo processo = getProcessoByNumero(numero);

		if (processo == null) {
			throw new ProcessoException("Não existe processo com número " + numero);
		}

		return processo;
	}

	private boolean vazio(String texto) {
		return texto == null || texto.isBlank();
	}

}
