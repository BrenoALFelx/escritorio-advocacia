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
import processo.controller.TribunalController;
import processo.controller.dtos.TribunalDto;
import processo.exception.TribunalException;

public class TribunalView extends JFrame {

	private static final long serialVersionUID = 1L;
	
	private static final TribunalController tribunalController = 
			MainController.getTribunalController();
	
	private JPanel contentPane;
	private JTextField txtSigla;
	private JTextField txtDescricao;
	private JTextField txtSecao;
	private JTable table;
	
	public TribunalView() {
		initialize();
	}

	private void initialize() {
		
		setTitle("Tribunal");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		
		setBounds(100, 100, 450, 296);
		
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("Sigla");
		lblNewLabel.setBounds(26, 11, 61, 16);
		contentPane.add(lblNewLabel);
		
		JLabel lblNewLabel_1 = new JLabel("Descrição");
		lblNewLabel_1.setBounds(26, 36, 61, 16);
		contentPane.add(lblNewLabel_1);
		
		JLabel lblNewLabel_2 = new JLabel("Seção");
		lblNewLabel_2.setBounds(26, 61, 61, 16);
		contentPane.add(lblNewLabel_2);
		
		txtSigla = new JTextField();
		txtSigla.setBounds(94, 6, 80, 26);
		txtSigla.setColumns(10);
		contentPane.add(txtSigla);
		
		txtDescricao = new JTextField();
		txtDescricao.setBounds(94, 31, 320, 26);
		txtDescricao.setColumns(10);
		contentPane.add(txtDescricao);
		
		txtSecao = new JTextField();
		txtSecao.setBounds(94, 56, 160, 26);
		txtSecao.setColumns(10);
		contentPane.add(txtSecao);
		
		JButton btnSalvar = new JButton("Salvar");
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSalvar();
			}
		});
		btnSalvar.setBounds(86, 89, 117, 29);
		contentPane.add(btnSalvar);
		
		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBuscar();
			}
		});
		btnBuscar.setBounds(183, 5, 71, 29);
		contentPane.add(btnBuscar);
		
		JButton btnListar = new JButton("Listar");
		btnListar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionListar();
			}
		});
		btnListar.setBounds(297, 89, 117, 29);
		contentPane.add(btnListar);
				
		table = new JTable();

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(25, 124, 389, 128);

		contentPane.add(scrollPane);		

	}

	protected void actionBuscar() {
		
		String sigla = txtSigla.getText();
		
		TribunalDto tribunalDto = tribunalController.getTribunalDtoBySigla(sigla);
		
		if (tribunalDto == null) {
			JOptionPane.showMessageDialog(this, "Não existe tribunal com sigla " + sigla);
			return;
		}
		
		txtDescricao.setText(tribunalDto.getDescricao());
		txtSecao.setText(tribunalDto.getSecao());
	}

	protected void actionSalvar() {
		
		String sigla = txtSigla.getText();
		String descricao = txtDescricao.getText();
		String secao = txtSecao.getText();
		
		TribunalDto tribunalDto = new TribunalDto(sigla, descricao, secao);
		
		try {
			tribunalController.addTribunal(tribunalDto);
			
		} catch (TribunalException e) {
			JOptionPane.showMessageDialog(this, "Erro ao incluir Tribunal: " + e.getMessage());
			return;
		}
		
		clear();
	}
	
	protected void actionListar() {
		
		List<TribunalDto> tribunalDtoList = tribunalController.getTribunalDtoList();
		
		populateTable(tribunalDtoList);
	}
	
	protected void populateTable(List<TribunalDto> tribunalDtoList) {

	    String[] columns = {"Sigla", "Descrição", "Seção"};

	    DefaultTableModel model = new DefaultTableModel(columns, 0);

	    for (TribunalDto tribunalDto : tribunalDtoList) {

	        Object[] row = {
	            tribunalDto.getSigla(),
	            tribunalDto.getDescricao(),
	            tribunalDto.getSecao()
	        };

	        model.addRow(row);
	    }

	    table.setModel(model);
	}
	
	protected void clear() {
		txtSigla.setText("");
		txtDescricao.setText("");
		txtSecao.setText("");
	}
}
