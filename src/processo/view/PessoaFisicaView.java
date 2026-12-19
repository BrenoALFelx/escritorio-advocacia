package processo.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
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
import processo.exception.PessoaException;

public class PessoaFisicaView extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final PessoaController pessoaController =
			MainController.getPessoaController();

	private JPanel contentPane;
	private JTextField txtCpf;
	private JTextField txtNome;
	private JTextField txtEmail;
	private JTextField txtTelefone;
	private JTable table;

	public PessoaFisicaView() {
		initialize();
	}

	private void initialize() {

		setTitle("Pessoa Física");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setBounds(100, 100, 450, 321);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblNewLabel = new JLabel("CPF");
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

		txtCpf = new JTextField();
		txtCpf.setBounds(94, 6, 140, 26);
		txtCpf.setColumns(10);
		contentPane.add(txtCpf);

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

		JButton btnSalvar = new JButton("Salvar");
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSalvar();
			}
		});
		btnSalvar.setBounds(86, 114, 117, 29);
		contentPane.add(btnSalvar);

		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBuscar();
			}
		});
		btnBuscar.setBounds(243, 5, 80, 29);
		contentPane.add(btnBuscar);
		
		JButton btnListar = new JButton("Listar");
		btnListar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionListar();
			}
		});
		btnListar.setBounds(297, 114, 117, 29);
		contentPane.add(btnListar);
		
		table = new JTable();
		
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(25, 149, 389, 128);
		
		contentPane.add(scrollPane);

	}

	protected void actionBuscar() {

		String cpf = txtCpf.getText();

		PessoaFisicaDto pessoaFisicaDto = pessoaController.getPessoaFisicaDtoByCpf(cpf);

		if (pessoaFisicaDto == null) {
			JOptionPane.showMessageDialog(this, "Não existe pessoa física com CPF " + cpf);
			return;
		}

		txtCpf.setText(pessoaFisicaDto.getCpf());
		txtNome.setText(pessoaFisicaDto.getNome());
		txtEmail.setText(pessoaFisicaDto.getEmail());
		txtTelefone.setText(pessoaFisicaDto.getTelefone());
	}

	protected void actionSalvar() {

		String cpf = txtCpf.getText();
		String nome = txtNome.getText();
		String email = txtEmail.getText();
		String telefone = txtTelefone.getText();

		PessoaFisicaDto pessoaFisicaDto = new PessoaFisicaDto(nome, email, telefone, cpf);

		try {
			pessoaController.addPessoaFisica(pessoaFisicaDto);

		} catch (PessoaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao incluir Pessoa Física: " + e.getMessage());
			return;
		}

		clear();
	}

	protected void actionListar() {
		
		List<PessoaFisicaDto> pessoaFisicaDtoList = pessoaController.getPessoaFisicaDtoList();
		
		populateTable(pessoaFisicaDtoList);
	}
	
	protected void populateTable(List<PessoaFisicaDto> pessoaFisicaDtoList) {
		
		String[] columns = {"CPF", "Nome", "E-mail", "Telefone"};
		
		DefaultTableModel model = new DefaultTableModel(columns, 0);
		
		for (PessoaFisicaDto pessoaFisicaDto : pessoaFisicaDtoList) {
			
			Object[] row = {
				pessoaFisicaDto.getCpf(),
				pessoaFisicaDto.getNome(),
				pessoaFisicaDto.getEmail(),
				pessoaFisicaDto.getTelefone()
			};
			
			model.addRow(row);
		}
		
		table.setModel(model);
	}
	
	protected void clear() {
		txtCpf.setText("");
		txtNome.setText("");
		txtEmail.setText("");
		txtTelefone.setText("");
	}
}
