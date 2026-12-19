package processo.view;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import processo.controller.MainController;
import processo.controller.PessoaController;
import processo.controller.ProcessoController;
import processo.controller.TribunalController;
import processo.controller.dtos.AdvogadoDto;
import processo.controller.dtos.AudienciaDto;
import processo.controller.dtos.DespesaDto;
import processo.controller.dtos.HonorariosDto;
import processo.controller.dtos.PessoaDto;
import processo.controller.dtos.ProcessoDto;
import processo.controller.dtos.TribunalDto;
import processo.exception.ProcessoException;
import processo.model.EFaseProcesso;
import processo.util.DataUtil;

// audiencias e despesas ficam na mesma tela do processo porque so existem dentro dele
public class ProcessoView extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final ProcessoController processoController =
			MainController.getProcessoController();

	private static final PessoaController pessoaController =
			MainController.getPessoaController();

	private static final TribunalController tribunalController =
			MainController.getTribunalController();

	// o indice escolhido na caixa e o mesmo indice na lista
	private List<TribunalDto> tribunalDtoList = new ArrayList<>();
	private List<PessoaDto> pessoaDtoList = new ArrayList<>();
	private List<AdvogadoDto> advogadoDtoList = new ArrayList<>();
	private List<ProcessoDto> processoDtoList = new ArrayList<>();

	// enquanto as caixas sao recarregadas nao lista nada
	private boolean carregando;

	private JPanel contentPane;

	private JTabbedPane tabbedPane;

	private JPanel processoPane;	// Painel de cadastro e listagem de processos

	private JTextField txtNumero;
	private JTextField txtDataAbertura;

	private JComboBox<String> cbbTribunal;
	private JComboBox<String> cbbCliente;
	private JComboBox<String> cbbParteContraria;
	private JComboBox<EFaseProcesso> cbbFase;

	private JTable table;

	private JPanel audienciaPane;	// Painel de audiencias

	private JComboBox<String> cbbProcessoAudiencia;
	private JTextField txtDataAudiencia;
	private JComboBox<String> cbbAdvogadoAudiencia;
	private JTextField txtRecomendacao;
	private JTextArea textAreaAudiencias;

	private JPanel despesaPane;		// Painel de custas e honorarios

	private JComboBox<String> cbbProcessoDespesa;
	private JComboBox<String> cbbTipoDespesa;
	private JTextField txtDataDespesa;
	private JTextField txtDescricao;
	private JComboBox<String> cbbAdvogadoDespesa;
	private JTextField txtValor;
	private JTextArea textAreaDespesas;

	private JPanel historicoPane;	// Painel de historico do processo

	private JComboBox<String> cbbProcessoHistorico;
	private JTextArea textAreaHistorico;

	public ProcessoView() {
		initialize();
	}

	private void initialize() {

		setTitle("Processo");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setBounds(100, 100, 760, 580);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));

		setContentPane(contentPane);

		tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		contentPane.add(tabbedPane, BorderLayout.CENTER);

		processoPane = new JPanel();
		audienciaPane = new JPanel();
		despesaPane = new JPanel();
		historicoPane = new JPanel();

		initProcessoPane();
		initAudienciaPane();
		initDespesaPane();
		initHistoricoPane();

		tabbedPane.add("Processos", processoPane);
		tabbedPane.add("Audiências", audienciaPane);
		tabbedPane.add("Despesas", despesaPane);
		tabbedPane.add("Histórico", historicoPane);

		// recarrega as caixas quando a janela volta a ficar ativa (ex: cadastrou tribunal em outra tela)
		addWindowListener(new WindowAdapter() {
			public void windowActivated(WindowEvent e) {
				carregarListas();
			}
		});

		carregarListas();
	}

	private void initProcessoPane() {

		processoPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("Número");
		lblNewLabel.setBounds(17, 20, 110, 16);
		processoPane.add(lblNewLabel);

		JLabel lblNewLabel_1 = new JLabel("Data abertura");
		lblNewLabel_1.setBounds(17, 50, 110, 16);
		processoPane.add(lblNewLabel_1);

		JLabel lblNewLabel_2 = new JLabel("Tribunal");
		lblNewLabel_2.setBounds(17, 80, 110, 16);
		processoPane.add(lblNewLabel_2);

		JLabel lblNewLabel_3 = new JLabel("Cliente");
		lblNewLabel_3.setBounds(17, 110, 110, 16);
		processoPane.add(lblNewLabel_3);

		JLabel lblNewLabel_4 = new JLabel("Parte contrária");
		lblNewLabel_4.setBounds(17, 140, 110, 16);
		processoPane.add(lblNewLabel_4);

		JLabel lblNewLabel_5 = new JLabel("Fase");
		lblNewLabel_5.setBounds(17, 170, 110, 16);
		processoPane.add(lblNewLabel_5);

		JLabel lblNewLabel_6 = new JLabel("(dd/mm/aaaa)");
		lblNewLabel_6.setBounds(265, 50, 100, 16);
		processoPane.add(lblNewLabel_6);

		txtNumero = new JTextField();
		txtNumero.setBounds(135, 15, 240, 26);
		txtNumero.setColumns(10);
		processoPane.add(txtNumero);

		txtDataAbertura = new JTextField();
		txtDataAbertura.setBounds(135, 45, 120, 26);
		txtDataAbertura.setColumns(10);
		processoPane.add(txtDataAbertura);

		cbbTribunal = new JComboBox<>();
		cbbTribunal.setBounds(135, 75, 420, 27);
		processoPane.add(cbbTribunal);

		cbbCliente = new JComboBox<>();
		cbbCliente.setBounds(135, 105, 420, 27);
		processoPane.add(cbbCliente);

		cbbParteContraria = new JComboBox<>();
		cbbParteContraria.setBounds(135, 135, 420, 27);
		processoPane.add(cbbParteContraria);

		cbbFase = new JComboBox<>();
		cbbFase.setModel(new DefaultComboBoxModel<EFaseProcesso>(EFaseProcesso.values()));
		cbbFase.setBounds(135, 165, 170, 27);
		processoPane.add(cbbFase);

		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBuscar();
			}
		});
		btnBuscar.setBounds(385, 14, 117, 29);
		processoPane.add(btnBuscar);

		JButton btnSalvar = new JButton("Salvar");
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSalvar();
			}
		});
		btnSalvar.setBounds(12, 210, 117, 29);
		processoPane.add(btnSalvar);

		JButton btnAlterarFase = new JButton("Alterar Fase");
		btnAlterarFase.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionAlterarFase();
			}
		});
		btnAlterarFase.setBounds(139, 210, 130, 29);
		processoPane.add(btnAlterarFase);

		JButton btnLimpar = new JButton("Limpar");
		btnLimpar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				clear();
			}
		});
		btnLimpar.setBounds(279, 210, 117, 29);
		processoPane.add(btnLimpar);

		JButton btnListar = new JButton("Listar");
		btnListar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionListar();
			}
		});
		btnListar.setBounds(406, 210, 117, 29);
		processoPane.add(btnListar);

		table = new JTable();

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(12, 250, 715, 245);

		processoPane.add(scrollPane);
	}

	private void initAudienciaPane() {

		audienciaPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("Processo");
		lblNewLabel.setBounds(17, 20, 110, 16);
		audienciaPane.add(lblNewLabel);

		JLabel lblNewLabel_1 = new JLabel("Data");
		lblNewLabel_1.setBounds(17, 55, 110, 16);
		audienciaPane.add(lblNewLabel_1);

		JLabel lblNewLabel_2 = new JLabel("Advogado");
		lblNewLabel_2.setBounds(17, 85, 110, 16);
		audienciaPane.add(lblNewLabel_2);

		JLabel lblNewLabel_3 = new JLabel("Recomendação");
		lblNewLabel_3.setBounds(17, 115, 110, 16);
		audienciaPane.add(lblNewLabel_3);

		JLabel lblNewLabel_4 = new JLabel("(dd/mm/aaaa)");
		lblNewLabel_4.setBounds(265, 55, 100, 16);
		audienciaPane.add(lblNewLabel_4);

		cbbProcessoAudiencia = new JComboBox<>();
		cbbProcessoAudiencia.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!carregando) {
					actionListarAudiencias();
				}
			}
		});
		cbbProcessoAudiencia.setBounds(135, 15, 300, 27);
		audienciaPane.add(cbbProcessoAudiencia);

		txtDataAudiencia = new JTextField();
		txtDataAudiencia.setBounds(135, 50, 120, 26);
		txtDataAudiencia.setColumns(10);
		audienciaPane.add(txtDataAudiencia);

		cbbAdvogadoAudiencia = new JComboBox<>();
		cbbAdvogadoAudiencia.setBounds(135, 80, 300, 27);
		audienciaPane.add(cbbAdvogadoAudiencia);

		txtRecomendacao = new JTextField();
		txtRecomendacao.setBounds(135, 110, 590, 26);
		txtRecomendacao.setColumns(10);
		audienciaPane.add(txtRecomendacao);

		JButton btnRegistrar = new JButton("Registrar");
		btnRegistrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionRegistrarAudiencia();
			}
		});
		btnRegistrar.setBounds(130, 150, 117, 29);
		audienciaPane.add(btnRegistrar);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(12, 195, 715, 300);
		audienciaPane.add(scrollPane);

		textAreaAudiencias = new JTextArea();
		textAreaAudiencias.setEditable(false);
		scrollPane.setViewportView(textAreaAudiencias);
	}

	private void initDespesaPane() {

		despesaPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("Processo");
		lblNewLabel.setBounds(17, 20, 110, 16);
		despesaPane.add(lblNewLabel);

		JLabel lblNewLabel_1 = new JLabel("Tipo");
		lblNewLabel_1.setBounds(17, 55, 110, 16);
		despesaPane.add(lblNewLabel_1);

		JLabel lblNewLabel_2 = new JLabel("Data");
		lblNewLabel_2.setBounds(17, 85, 110, 16);
		despesaPane.add(lblNewLabel_2);

		JLabel lblNewLabel_3 = new JLabel("Descrição");
		lblNewLabel_3.setBounds(17, 115, 110, 16);
		despesaPane.add(lblNewLabel_3);

		JLabel lblNewLabel_4 = new JLabel("Advogado");
		lblNewLabel_4.setBounds(17, 145, 110, 16);
		despesaPane.add(lblNewLabel_4);

		JLabel lblNewLabel_5 = new JLabel("Valor");
		lblNewLabel_5.setBounds(17, 175, 110, 16);
		despesaPane.add(lblNewLabel_5);

		JLabel lblNewLabel_6 = new JLabel("(dd/mm/aaaa)");
		lblNewLabel_6.setBounds(265, 85, 100, 16);
		despesaPane.add(lblNewLabel_6);

		JLabel lblNewLabel_7 = new JLabel("(0,00)");
		lblNewLabel_7.setBounds(265, 175, 100, 16);
		despesaPane.add(lblNewLabel_7);

		cbbProcessoDespesa = new JComboBox<>();
		cbbProcessoDespesa.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!carregando) {
					actionListarDespesas();
				}
			}
		});
		cbbProcessoDespesa.setBounds(135, 15, 300, 27);
		despesaPane.add(cbbProcessoDespesa);

		cbbTipoDespesa = new JComboBox<>();
		cbbTipoDespesa.setModel(new DefaultComboBoxModel<String>(new String[] {"Custa", "Honorários"}));
		cbbTipoDespesa.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionTipoDespesa();
			}
		});
		cbbTipoDespesa.setBounds(135, 50, 170, 27);
		despesaPane.add(cbbTipoDespesa);

		txtDataDespesa = new JTextField();
		txtDataDespesa.setBounds(135, 80, 120, 26);
		txtDataDespesa.setColumns(10);
		despesaPane.add(txtDataDespesa);

		txtDescricao = new JTextField();
		txtDescricao.setBounds(135, 110, 420, 26);
		txtDescricao.setColumns(10);
		despesaPane.add(txtDescricao);

		cbbAdvogadoDespesa = new JComboBox<>();
		cbbAdvogadoDespesa.setBounds(135, 140, 300, 27);
		despesaPane.add(cbbAdvogadoDespesa);

		txtValor = new JTextField();
		txtValor.setBounds(135, 170, 120, 26);
		txtValor.setColumns(10);
		despesaPane.add(txtValor);

		JButton btnLancar = new JButton("Lançar");
		btnLancar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionLancarDespesa();
			}
		});
		btnLancar.setBounds(130, 210, 117, 29);
		despesaPane.add(btnLancar);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(12, 250, 715, 245);
		despesaPane.add(scrollPane);

		textAreaDespesas = new JTextArea();
		textAreaDespesas.setEditable(false);
		scrollPane.setViewportView(textAreaDespesas);

		actionTipoDespesa();
	}

	private void initHistoricoPane() {

		historicoPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("Processo");
		lblNewLabel.setBounds(17, 20, 110, 16);
		historicoPane.add(lblNewLabel);

		cbbProcessoHistorico = new JComboBox<>();
		cbbProcessoHistorico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!carregando) {
					actionListarHistorico();
				}
			}
		});
		cbbProcessoHistorico.setBounds(135, 15, 300, 27);
		historicoPane.add(cbbProcessoHistorico);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(12, 55, 715, 440);
		historicoPane.add(scrollPane);

		textAreaHistorico = new JTextArea();
		textAreaHistorico.setEditable(false);
		scrollPane.setViewportView(textAreaHistorico);
	}

	// caixas de selecao

	protected void carregarListas() {

		carregando = true;

		tribunalDtoList = tribunalController.getTribunalDtoList();
		pessoaDtoList = pessoaController.getPessoaDtoList();
		advogadoDtoList = pessoaController.getAdvogadoDtoList();
		processoDtoList = processoController.getProcessoDtoList();

		List<String> tribunais = new ArrayList<>();
		for (TribunalDto tribunalDto : tribunalDtoList)
			tribunais.add(tribunalDto.getSigla() + " - " + tribunalDto.getDescricao());

		List<String> pessoas = new ArrayList<>();
		for (PessoaDto pessoaDto : pessoaDtoList)
			pessoas.add(pessoaDto.getCadastroRF() + " - " + pessoaDto.getNome());

		List<String> advogados = new ArrayList<>();
		for (AdvogadoDto advogadoDto : advogadoDtoList)
			advogados.add(advogadoDto.getNome() + " (OAB " + advogadoDto.getRegistro() + ")");

		List<String> processos = new ArrayList<>();
		for (ProcessoDto processoDto : processoDtoList)
			processos.add(processoDto.getNumero());

		preencherCaixa(cbbTribunal, tribunais);
		preencherCaixa(cbbCliente, pessoas);
		preencherCaixa(cbbParteContraria, pessoas);

		preencherCaixa(cbbAdvogadoAudiencia, advogados);
		preencherCaixa(cbbAdvogadoDespesa, advogados);

		preencherCaixa(cbbProcessoAudiencia, processos);
		preencherCaixa(cbbProcessoDespesa, processos);
		preencherCaixa(cbbProcessoHistorico, processos);

		carregando = false;

		actionListarAudiencias();
		actionListarDespesas();
		actionListarHistorico();
	}

	// troca os itens da caixa sem perder o que estava selecionado
	private void preencherCaixa(JComboBox<String> caixa, List<String> itens) {

		Object selecionado = caixa.getSelectedItem();

		caixa.setModel(new DefaultComboBoxModel<String>(new Vector<String>(itens)));

		if (selecionado != null && itens.contains(selecionado)) {
			caixa.setSelectedItem(selecionado);
		} else {
			caixa.setSelectedIndex(-1);
		}
	}

	private String getSiglaTribunal() {

		int indice = cbbTribunal.getSelectedIndex();

		if (indice < 0) {
			return null;
		}

		return tribunalDtoList.get(indice).getSigla();
	}

	private String getCadastroPessoa(JComboBox<String> caixa) {

		int indice = caixa.getSelectedIndex();

		if (indice < 0) {
			return null;
		}

		return pessoaDtoList.get(indice).getCadastroRF();
	}

	private String getCpfAdvogado(JComboBox<String> caixa) {

		int indice = caixa.getSelectedIndex();

		if (indice < 0) {
			return null;
		}

		return advogadoDtoList.get(indice).getCpf();
	}

	private String getNumeroProcesso(JComboBox<String> caixa) {

		int indice = caixa.getSelectedIndex();

		if (indice < 0) {
			return null;
		}

		return processoDtoList.get(indice).getNumero();
	}

	private int indiceTribunal(String sigla) {

		for (int i = 0; i < tribunalDtoList.size(); i++) {
			if (tribunalDtoList.get(i).getSigla().equals(sigla)) {
				return i;
			}
		}

		return -1;
	}

	private int indicePessoa(String cadastroRF) {

		for (int i = 0; i < pessoaDtoList.size(); i++) {
			if (pessoaDtoList.get(i).getCadastroRF().equals(cadastroRF)) {
				return i;
			}
		}

		return -1;
	}

	private String nomePessoa(String cadastroRF) {

		int indice = indicePessoa(cadastroRF);

		if (indice < 0) {
			return cadastroRF;
		}

		return pessoaDtoList.get(indice).getNome();
	}

	// aba Processos

	protected void actionBuscar() {

		String numero = txtNumero.getText();

		ProcessoDto processoDto = processoController.getProcessoDtoByNumero(numero);

		if (processoDto == null) {
			JOptionPane.showMessageDialog(this, "Não existe processo com número " + numero);
			return;
		}

		txtNumero.setText(processoDto.getNumero());
		txtDataAbertura.setText(DataUtil.format(processoDto.getDataAbertura()));

		cbbTribunal.setSelectedIndex(indiceTribunal(processoDto.getSiglaTribunal()));
		cbbCliente.setSelectedIndex(indicePessoa(processoDto.getCadastroCliente()));
		cbbParteContraria.setSelectedIndex(indicePessoa(processoDto.getCadastroParteContraria()));
		cbbFase.setSelectedItem(processoDto.getFase());
	}

	protected void actionSalvar() {

		String numero = txtNumero.getText();
		String siglaTribunal = getSiglaTribunal();
		String cliente = getCadastroPessoa(cbbCliente);
		String parteContraria = getCadastroPessoa(cbbParteContraria);

		EFaseProcesso fase = (EFaseProcesso) cbbFase.getSelectedItem();

		try {
			LocalDate dataAbertura = DataUtil.parse(txtDataAbertura.getText());

			ProcessoDto processoDto = new ProcessoDto(numero, dataAbertura, fase, siglaTribunal, cliente, parteContraria);

			processoController.addProcesso(processoDto);

		} catch (DateTimeParseException e) {
			JOptionPane.showMessageDialog(this, "Formato campo data: dd/mm/aaaa");
			return;

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, "Erro ao incluir Processo: " + e.getMessage());
			return;
		}

		clear();

		carregarListas();
		actionListar();
	}

	protected void actionAlterarFase() {

		String numero = txtNumero.getText();

		EFaseProcesso fase = (EFaseProcesso) cbbFase.getSelectedItem();

		try {
			processoController.alterarFase(numero, fase);

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, "Erro ao alterar Fase: " + e.getMessage());
			return;
		}

		JOptionPane.showMessageDialog(this, "Fase do processo " + numero + " alterada para " + fase);

		actionListar();
	}

	protected void actionListar() {

		List<ProcessoDto> lista = processoController.getProcessoDtoList();

		populateTable(lista);
	}

	protected void populateTable(List<ProcessoDto> lista) {

		String[] columns = {"Número", "Abertura", "Fase", "Tribunal", "Cliente", "Parte contrária"};

		DefaultTableModel model = new DefaultTableModel(columns, 0);

		for (ProcessoDto processoDto : lista) {

			Object[] row = {
				processoDto.getNumero(),
				DataUtil.format(processoDto.getDataAbertura()),
				processoDto.getFase(),
				processoDto.getSiglaTribunal(),
				nomePessoa(processoDto.getCadastroCliente()),
				nomePessoa(processoDto.getCadastroParteContraria())
			};

			model.addRow(row);
		}

		table.setModel(model);
	}

	protected void clear() {
		txtNumero.setText("");
		txtDataAbertura.setText("");
		cbbTribunal.setSelectedIndex(-1);
		cbbCliente.setSelectedIndex(-1);
		cbbParteContraria.setSelectedIndex(-1);
		cbbFase.setSelectedIndex(0);
	}

	// aba Audiencias

	protected void actionRegistrarAudiencia() {

		String numeroProcesso = getNumeroProcesso(cbbProcessoAudiencia);
		String cpfAdvogado = getCpfAdvogado(cbbAdvogadoAudiencia);
		String recomendacao = txtRecomendacao.getText();

		try {
			LocalDate data = DataUtil.parse(txtDataAudiencia.getText());

			AudienciaDto audienciaDto = new AudienciaDto(numeroProcesso, data, recomendacao, cpfAdvogado);

			processoController.addAudiencia(audienciaDto);

		} catch (DateTimeParseException e) {
			JOptionPane.showMessageDialog(this, "Formato campo data: dd/mm/aaaa");
			return;

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, "Erro ao registrar Audiência: " + e.getMessage());
			return;
		}

		clearAudiencia();

		actionListarAudiencias();
	}

	// historico de audiencias do processo escolhido
	protected void actionListarAudiencias() {

		String numeroProcesso = getNumeroProcesso(cbbProcessoAudiencia);

		textAreaAudiencias.setText(null);

		if (numeroProcesso == null) {
			return;
		}

		try {
			List<String> lista = processoController.getAudiencias(numeroProcesso);

			if (lista.isEmpty()) {
				textAreaAudiencias.append("Nenhuma audiência registrada.\n");
			}

			for (String audiencia : lista) {
				textAreaAudiencias.append(String.format("%s\n", audiencia));
			}

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, e.getMessage());
		}
	}

	protected void clearAudiencia() {
		txtDataAudiencia.setText("");
		cbbAdvogadoAudiencia.setSelectedIndex(-1);
		txtRecomendacao.setText("");
	}

	// aba Despesas

	// custa usa a descricao, honorarios usam o advogado
	protected void actionTipoDespesa() {

		boolean custa = cbbTipoDespesa.getSelectedIndex() == 0;

		txtDescricao.setEnabled(custa);
		cbbAdvogadoDespesa.setEnabled(!custa);
	}

	protected void actionLancarDespesa() {

		String numeroProcesso = getNumeroProcesso(cbbProcessoDespesa);

		try {
			LocalDate data = DataUtil.parse(txtDataDespesa.getText());

			// aceita virgula ou ponto como separador decimal
			double valor = Double.parseDouble(txtValor.getText().replace(",", "."));

			if (cbbTipoDespesa.getSelectedIndex() == 0) {

				String descricao = txtDescricao.getText();

				processoController.addCusta(new DespesaDto(numeroProcesso, data, descricao, valor));

			} else {

				String cpfAdvogado = getCpfAdvogado(cbbAdvogadoDespesa);

				processoController.addHonorarios(new HonorariosDto(numeroProcesso, data, cpfAdvogado, valor));
			}

		} catch (DateTimeParseException e) {
			JOptionPane.showMessageDialog(this, "Formato campo data: dd/mm/aaaa");
			return;

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Formato campo valor: 0,00");
			return;

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, "Erro ao lançar Despesa: " + e.getMessage());
			return;
		}

		clearDespesa();

		actionListarDespesas();
	}

	// custas e honorarios do processo escolhido, com o total
	protected void actionListarDespesas() {

		String numeroProcesso = getNumeroProcesso(cbbProcessoDespesa);

		textAreaDespesas.setText(null);

		if (numeroProcesso == null) {
			return;
		}

		try {
			List<String> lista = processoController.getCustas(numeroProcesso);

			if (lista.isEmpty()) {
				textAreaDespesas.append("Nenhuma despesa lançada.\n");
			}

			for (String despesa : lista) {
				textAreaDespesas.append(String.format("%s\n", despesa));
			}

			textAreaDespesas.append(String.format("\nTotal das custas: R$ %.2f\n",
					processoController.getTotalCustas(numeroProcesso)));

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, e.getMessage());
		}
	}

	protected void clearDespesa() {
		txtDataDespesa.setText("");
		txtDescricao.setText("");
		cbbAdvogadoDespesa.setSelectedIndex(-1);
		txtValor.setText("");
	}

	// aba Historico

	protected void actionListarHistorico() {

		String numeroProcesso = getNumeroProcesso(cbbProcessoHistorico);

		textAreaHistorico.setText(null);

		if (numeroProcesso == null) {
			return;
		}

		try {
			for (String linha : processoController.getHistorico(numeroProcesso)) {
				textAreaHistorico.append(String.format("%s\n", linha));
			}

		} catch (ProcessoException e) {
			JOptionPane.showMessageDialog(this, e.getMessage());
		}
	}
}
