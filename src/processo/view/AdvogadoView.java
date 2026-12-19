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
import processo.controller.dtos.AdvogadoDto;
import processo.exception.PessoaException;

public class AdvogadoView extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final PessoaController pessoaController =
			MainController.getPessoaController();

	private JPanel contentPane;
	private JTextField txtCpf;
	private JTextField txtNome;
	private JTextField txtEmail;
	private JTextField txtTelefone;
	private JTextField txtRegistro;
	private JTable table;

	public AdvogadoView() {
		initialize();
	}

	private void initialize() {

		setTitle("Advogado");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setBounds(100, 100, 560, 346);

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

		JLabel lblNewLabel_4 = new JLabel("OAB");
		lblNewLabel_4.setBounds(26, 111, 61, 16);
		contentPane.add(lblNewLabel_4);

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

		txtRegistro = new JTextField();
		txtRegistro.setBounds(94, 106, 140, 26);
		txtRegistro.setColumns(10);
		contentPane.add(txtRegistro);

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
		btnBuscar.setBounds(243, 5, 80, 29);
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

	}

	protected void actionBuscar() {

		String cpf = txtCpf.getText();

		AdvogadoDto advogadoDto = pessoaController.getAdvogadoDtoByCpf(cpf);

		if (advogadoDto == null) {
			JOptionPane.showMessageDialog(this, "Não existe advogado com CPF " + cpf);
			return;
		}

		txtCpf.setText(advogadoDto.getCpf());
		txtNome.setText(advogadoDto.getNome());
		txtEmail.setText(advogadoDto.getEmail());
		txtTelefone.setText(advogadoDto.getTelefone());
		txtRegistro.setText(advogadoDto.getRegistro());
	}

	protected void actionSalvar() {

		String cpf = txtCpf.getText();
		String nome = txtNome.getText();
		String email = txtEmail.getText();
		String telefone = txtTelefone.getText();
		String registro = txtRegistro.getText();

		AdvogadoDto advogadoDto = new AdvogadoDto(nome, email, telefone, cpf, registro);

		try {
			pessoaController.addAdvogado(advogadoDto);

		} catch (PessoaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao incluir Advogado: " + e.getMessage());
			return;
		}

		clear();
	}

	protected void actionListar() {
		
		List<AdvogadoDto> advogadoDtoList = pessoaController.getAdvogadoDtoList();
		
		populateTable(advogadoDtoList);
	}
	
	protected void populateTable(List<AdvogadoDto> advogadoDtoList) {
		
		String[] columns = {"CPF", "Nome", "OAB", "E-mail", "Telefone"};
		
		DefaultTableModel model = new DefaultTableModel(columns, 0);
		
		for (AdvogadoDto advogadoDto : advogadoDtoList) {
			
			Object[] row = {
				advogadoDto.getCpf(),
				advogadoDto.getNome(),
				advogadoDto.getRegistro(),
				advogadoDto.getEmail(),
				advogadoDto.getTelefone()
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
		txtRegistro.setText("");
	}
}
