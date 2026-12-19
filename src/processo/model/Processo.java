package processo.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import processo.exception.AudienciaException;
import processo.exception.DespesaException;
import processo.exception.ProcessoException;
import processo.util.DataUtil;

public class Processo implements Serializable {

	private static final long serialVersionUID = -1892725462107136568L;

	private final String numero;
	private final LocalDate dataAbertura;
	private EFaseProcesso fase;

	private final Tribunal tribunal;

	private final Pessoa cliente;
	private final Pessoa parteContraria;

	// composicao: audiencias e custas so existem dentro do processo
	private List<Audiencia> audiencias = new ArrayList<>();
	private List<Despesa> custas = new ArrayList<>();

	public Processo(String numero, LocalDate dataAbertura, EFaseProcesso fase, Tribunal tribunal, Pessoa cliente,
			Pessoa parteContraria) throws ProcessoException {

		if (numero == null || numero.isBlank()) {
			throw new ProcessoException("Número é obrigatório.");
		}

		if (dataAbertura == null) {
			throw new ProcessoException("Data de abertura é obrigatória.");
		}

		if (dataAbertura.isAfter(LocalDate.now())) {
			throw new ProcessoException("Data de abertura não pode ser futura.");
		}

		if (fase == null) {
			throw new ProcessoException("Fase é obrigatória.");
		}

		if (tribunal == null) {
			throw new ProcessoException("Tribunal é obrigatório.");
		}

		if (cliente == null) {
			throw new ProcessoException("Cliente é obrigatório.");
		}

		if (parteContraria == null) {
			throw new ProcessoException("Parte contrária é obrigatória.");
		}

		if (cliente == parteContraria) {
			throw new ProcessoException("Cliente e parte contrária devem ser pessoas diferentes.");
		}

		this.numero = numero.trim();
		this.dataAbertura = dataAbertura;
		this.fase = fase;
		this.tribunal = tribunal;
		this.cliente = cliente;
		this.parteContraria = parteContraria;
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

	public void setFase(EFaseProcesso fase) throws ProcessoException {

		if (fase == null) {
			throw new ProcessoException("Fase é obrigatória.");
		}

		this.fase = fase;
	}

	public Tribunal getTribunal() {
		return tribunal;
	}

	public Pessoa getCliente() {
		return cliente;
	}

	public Pessoa getParteContraria() {
		return parteContraria;
	}

	public void addAudiencia(LocalDate data, String recomendacao, Advogado advogado) throws AudienciaException {

		if (data != null && data.isBefore(dataAbertura)) {
			throw new AudienciaException("Data da audiência anterior à abertura do processo.");
		}

		audiencias.add(new Audiencia(data, recomendacao, advogado));
	}

	public void addCusta(LocalDate data, String descricao, double valor) throws DespesaException {
		custas.add(new Despesa(data, descricao, valor));
	}

	// honorarios entram como despesa do processo
	public void addHonorarios(LocalDate data, Advogado advogado, double valor) throws DespesaException {

		if (advogado == null) {
			throw new DespesaException("Advogado é obrigatório.");
		}

		String descricao = "Honorários - " + advogado.getNome() + " (OAB " + advogado.getRegistro() + ")";

		addCusta(data, descricao, valor);
	}

	public List<String> getAudiencias() {

		List<String> lista = new ArrayList<>();

		for (Audiencia audiencia : audiencias)
			lista.add(audiencia.toString());

		return lista;
	}

	public List<String> getCustas() {

		List<String> lista = new ArrayList<>();

		for (Despesa despesa : custas)
			lista.add(despesa.toString());

		return lista;
	}

	public double getTotalCustas() {

		double total = 0;

		for (Despesa despesa : custas)
			total += despesa.getValor();

		return total;
	}

	@Override
	public String toString() {
		return "Processo " + numero + " - " + fase + " - Abertura: " + DataUtil.format(dataAbertura)
				+ "\nTribunal: " + tribunal
				+ "\nCliente: " + cliente
				+ "\nParte contrária: " + parteContraria;
	}

}
