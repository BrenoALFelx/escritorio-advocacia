package processo.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import processo.controller.MainController;
import processo.controller.PessoaController;
import processo.controller.dtos.PessoaFisicaDto;
import processo.controller.dtos.PessoaJuridicaDto;
import processo.exception.PessoaException;

public class PessoaJuridicaView extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final PessoaController pessoaController =
			MainController.getPessoaController();

	private JPanel contentPane;
	private JTextField txtCnpj;
	private JTextField txtNome;
	private JTextField txtEmail;
	private JTextField txtTelefone;
	private JComboBox<String> cbbPreposto;
	private JTable table;

	// prepostos da caixa (o indice da caixa e o mesmo da lista)
	private List<PessoaFisicaDto> prepostoDtoList = new ArrayList<>();

	public PessoaJuridicaView() {
		initialize();
	}

	private void initialize() {

		setTitle("Pessoa Jurídica");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setBounds(100, 100, 560, 346);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("CNPJ");
		lblNewLabel.setBounds(26, 11, 61, 16);
		contentPane.add(lblNewLabel);

		JLabel lblNewLabel_1 = new JLabel("Nome");
		lblNewLabel_1.setBounds(26, 36, 61, 16);
		contentPane.add(lblNewLabel_1);

		JLabel lblNewLabel_2 = new JLabel("E-mail");
		lblNewLabel_2.setBounds(26, 61, 61, 16);
		contentPane.add(lblNewLabel_2);

		JLabel lblNewLabel_3 = new JLabel("Telefone");
		lblNewLabel_3.setBounds(26, 86, 61, 16);
		contentPane.add(lblNewLabel_3);

		JLabel lblNewLabel_4 = new JLabel("Preposto");
		lblNewLabel_4.setBounds(26, 111, 61, 16);
		contentPane.add(lblNewLabel_4);


		txtCnpj = new JTextField();
		txtCnpj.setBounds(94, 6, 160, 26);
		txtCnpj.setColumns(10);
		contentPane.add(txtCnpj);

		txtNome = new JTextField();
		txtNome.setBounds(94, 31, 320, 26);
		txtNome.setColumns(10);
		contentPane.add(txtNome);

		txtEmail = new JTextField();
		txtEmail.setBounds(94, 56, 320, 26);
		txtEmail.setColumns(10);
		contentPane.add(txtEmail);

		txtTelefone = new JTextField();
		txtTelefone.setBounds(94, 81, 160, 26);
		txtTelefone.setColumns(10);
		contentPane.add(txtTelefone);

		cbbPreposto = new JComboBox<>();
		cbbPreposto.setBounds(94, 105, 320, 27);
		contentPane.add(cbbPreposto);

		JButton btnSalvar = new JButton("Salvar");
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSalvar();
			}
		});
		btnSalvar.setBounds(86, 139, 117, 29);
		contentPane.add(btnSalvar);

		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBuscar();
			}
		});
		btnBuscar.setBounds(263, 5, 80, 29);
		contentPane.add(btnBuscar);
		
		JButton btnListar = new JButton("Listar");
		btnListar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionListar();
			}
		});
		btnListar.setBounds(297, 139, 117, 29);
		contentPane.add(btnListar);
		
		table = new JTable();
		
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(25, 174, 500, 128);
		
		contentPane.add(scrollPane);

		
		// recarrega os prepostos quando a janela volta a ficar ativa (ex: cadastrou pessoa fisica)
		addWindowListener(new WindowAdapter() {
			public void windowActivated(WindowEvent e) {
				carregarPrepostos();
			}
		});
		
		carregarPrepostos();
	}

	protected void actionBuscar() {

		String cnpj = txtCnpj.getText();

		PessoaJuridicaDto pessoaJuridicaDto = pessoaController.getPessoaJuridicaDtoByCnpj(cnpj);

		if (pessoaJuridicaDto == null) {
			JOptionPane.showMessageDialog(this, "Não existe pessoa jurídica com CNPJ " + cnpj);
			return;
		}

		txtCnpj.setText(pessoaJuridicaDto.getCnpj());
		txtNome.setText(pessoaJuridicaDto.getNome());
		txtEmail.setText(pessoaJuridicaDto.getEmail());
		txtTelefone.setText(pessoaJuridicaDto.getTelefone());
		cbbPreposto.setSelectedIndex(indicePreposto(pessoaJuridicaDto.getCpfPreposto()));
	}

	protected void actionSalvar() {

		String cnpj = txtCnpj.getText();
		String nome = txtNome.getText();
		String email = txtEmail.getText();
		String telefone = txtTelefone.getText();
		String cpfPreposto = getCpfPreposto();

		PessoaJuridicaDto pessoaJuridicaDto = new PessoaJuridicaDto(nome, email, telefone, cnpj, cpfPreposto);

		try {
			pessoaController.addPessoaJuridica(pessoaJuridicaDto);

		} catch (PessoaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao incluir Pessoa Jurídica: " + e.getMessage());
			return;
		}

		clear();
	}

	protected void actionListar() {
		
		List<PessoaJuridicaDto> pessoaJuridicaDtoList = pessoaController.getPessoaJuridicaDtoList();
		
		populateTable(pessoaJuridicaDtoList);
	}
	
	protected void populateTable(List<PessoaJuridicaDto> pessoaJuridicaDtoList) {
		
		String[] columns = {"CNPJ", "Nome", "E-mail", "Telefone", "Preposto"};
		
		DefaultTableModel model = new DefaultTableModel(columns, 0);
		
		for (PessoaJuridicaDto pessoaJuridicaDto : pessoaJuridicaDtoList) {
			
			Object[] row = {
				pessoaJuridicaDto.getCnpj(),
				pessoaJuridicaDto.getNome(),
				pessoaJuridicaDto.getEmail(),
				pessoaJuridicaDto.getTelefone(),
				pessoaJuridicaDto.getCpfPreposto()
			};
			
			model.addRow(row);
		}
		
		table.setModel(model);
	}
	
	protected void carregarPrepostos() {
		
		Object selecionado = cbbPreposto.getSelectedItem();
		
		prepostoDtoList = pessoaController.getPessoaFisicaDtoList();
		
		Vector<String> itens = new Vector<String>();
		for (PessoaFisicaDto pessoaFisicaDto : prepostoDtoList)
			itens.add(pessoaFisicaDto.getCpf() + " - " + pessoaFisicaDto.getNome());
		
		cbbPreposto.setModel(new DefaultComboBoxModel<String>(itens));
		
		if (selecionado != null && itens.contains(selecionado)) {
			cbbPreposto.setSelectedItem(selecionado);
		} else {
			cbbPreposto.setSelectedIndex(-1);
		}
	}
	
	private String getCpfPreposto() {
		
		int indice = cbbPreposto.getSelectedIndex();
		
		if (indice < 0) {
			return null;
		}
		
		return prepostoDtoList.get(indice).getCpf();
	}
	
	private int indicePreposto(String cpf) {
		
		for (int i = 0; i < prepostoDtoList.size(); i++) {
			if (prepostoDtoList.get(i).getCpf().equals(cpf)) {
				return i;
			}
		}
		
		return -1;
	}
	
	protected void clear() {
		txtCnpj.setText("");
		txtNome.setText("");
		txtEmail.setText("");
		txtTelefone.setText("");
		cbbPreposto.setSelectedIndex(-1);
	}
}
