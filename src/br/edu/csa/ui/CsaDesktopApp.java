package br.edu.csa.ui;

import br.edu.csa.exception.DadosInvalidosException;
import br.edu.csa.exception.EntidadeNaoEncontradaException;
import br.edu.csa.exception.PersistenciaException;
import br.edu.csa.model.Instituicao;
import br.edu.csa.repository.JdbcCrudDashboardDao;
import br.edu.csa.repository.JdbcCrudDashboardDao.AlunoRegistro;
import br.edu.csa.repository.JdbcCrudDashboardDao.PictogramaRegistro;
import br.edu.csa.repository.JdbcCrudDashboardDao.ProfessorRegistro;
import br.edu.csa.repository.JdbcCrudDashboardDao.ResultadoConsultaSql;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Interface Gráfica Desktop em Java Swing — Sistema de CRUD(CSA).
 * Visual alinhado à identidade azul-esverdeada (Teal) da aplicação CSA.
 */
public class CsaDesktopApp extends JFrame {

    private final JdbcCrudDashboardDao dao;

    // Paleta de cores idêntica ao HTML do aplicativo CSA
    private static final Color TEAL_DARK   = new Color(15, 118, 110);  // #0F766E (--teal-d)
    private static final Color TEAL_MAIN   = new Color(13, 148, 136);  // #0D9488 (--teal)
    private static final Color TEAL_BRIGHT = new Color(45, 212, 191);  // #2DD4BF (gradiente login)
    private static final Color TEAL_LIGHT  = new Color(204, 251, 241); // #CCFBF1 (--teal-l)
    private static final Color TEAL_MID    = new Color(153, 246, 228); // #99F6E4 (--teal-m)

    private static final Color COR_FUNDO    = new Color(241, 245, 244); // #F1F5F4 (--bg)
    private static final Color COR_SURFACE  = Color.WHITE;              // #FFFFFF (--surface)
    private static final Color COR_SURFACE2 = new Color(248, 250, 250); // #F8FAFA (--surface2)
    private static final Color COR_BORDA    = new Color(226, 236, 234); // #E2ECEA (--border)

    private static final Color TEXTO_PRINCIPAL  = new Color(13, 31, 28);    // #0D1F1C (--text)
    private static final Color TEXTO_SECUNDARIO = new Color(45, 74, 69);    // #2D4A45 (--text2)
    private static final Color TEXTO_SUAVE      = new Color(107, 143, 137); // #6B8F89 (--text3)
    private static final Color COR_EXCLUIR      = new Color(244, 63, 94);   // #F43F5E (--rose)

    private JButton btnBancoDados;

    // --- Componentes 1: Instituição ---
    private JTextField txtInstCnpj;
    private JTextField txtInstNome;
    private JTextField txtInstMunicipio;
    private DefaultTableModel modelInst;
    private JTable tblInst;

    // --- Componentes 2: Professor ---
    private String profIdSelecionado = "";
    private JTextField txtProfNome;
    private JTextField txtProfEmail;
    private JTextField txtProfMatricula;
    private JTextField txtProfFuncao;
    private JTextField txtProfCargo;
    private JComboBox<InstituicaoItem> cbProfInstituicao;
    private JComboBox<String> cbProfTurma;
    private DefaultTableModel modelProf;
    private JTable tblProf;

    // --- Componentes 3: Aluno ---
    private String alunoIdSelecionado = "";
    private JTextField txtAlunoNome;
    private JTextField txtAlunoMatricula;
    private JComboBox<String> cbAlunoNivel;
    private JComboBox<String> cbAlunoTurma;
    private JTextField txtAlunoEmail;
    private JComboBox<String> cbAlunoStatus;
    private DefaultTableModel modelAluno;
    private JTable tblAluno;

    // --- Componentes 4: Pictograma ---
    private String picIdSelecionado = "";
    private JTextField txtPicNome;
    private JComboBox<String> cbPicCategoria;
    private JTextField txtPicDescricao;
    private JTextField txtPicTextoAudio;
    private JTextField txtPicUrl;
    private JCheckBox chkPicAtiva;
    private DefaultTableModel modelPic;
    private JTable tblPic;
    private JLabel lblPicPreview;
    private JLabel lblPicPreviewTitulo;
    private final Map<String, ImageIcon> cacheImagensPic = new ConcurrentHashMap<>();

    // --- Componentes Aba 2: Dashboard ---
    private JLabel lblKpiInstituicoes;
    private JLabel lblKpiProfessores;
    private JLabel lblKpiAlunos;
    private JLabel lblKpiPictogramas;
    private JComboBox<InstituicaoItem> cbDashboardInstituicao;
    private JComboBox<String> cbDashboardTurno;
    private JTextField txtDashboardBusca;
    private DefaultTableModel modelDashboard;
    private JTable tblDashboard;
    private GraficoBarrasPanel painelGrafico;

    private static class InstituicaoItem {
        final long cnpj;
        final String label;

        InstituicaoItem(long cnpj, String label) {
            this.cnpj = cnpj;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public CsaDesktopApp() {
        super("Sistema de CRUD(CSA)");
        this.dao = new JdbcCrudDashboardDao();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout(0, 0));

        add(criarCabecalhoGradiente(), BorderLayout.NORTH);

        JTabbedPane abasPrincipais = new JTabbedPane();
        abasPrincipais.setFont(new Font("SansSerif", Font.BOLD, 14));
        abasPrincipais.setBackground(COR_SURFACE);
        abasPrincipais.setForeground(TEXTO_PRINCIPAL);
        abasPrincipais.setBorder(new EmptyBorder(10, 14, 14, 14));

        abasPrincipais.addTab("   Cadastros   ", criarPainelFormularioCrud());
        abasPrincipais.addTab("   Dashboard   ", criarPainelDashboard());

        abasPrincipais.addChangeListener(e -> {
            if (abasPrincipais.getSelectedIndex() == 1) {
                atualizarDashboardCompleto();
            }
        });

        add(abasPrincipais, BorderLayout.CENTER);

        recarregarTudo();
    }

    // =========================================================================
    // CABEÇALHO COM GRADIENTE IDÊNTICO À TELA DE LOGIN DO CSA (.lhero)
    // =========================================================================
    private JPanel criarCabecalhoGradiente() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Gradiente 150deg igual à classe .lhero do HTML (#0F766E -> #0D9488 -> #2DD4BF)
                LinearGradientPaint grad = new LinearGradientPaint(
                        0, 0, w, h,
                        new float[]{0.0f, 0.55f, 1.0f},
                        new Color[]{TEAL_DARK, TEAL_MAIN, TEAL_BRIGHT}
                );
                g2.setPaint(grad);
                g2.fillRect(0, 0, w, h);

                // Círculos translúcidos decorativos idênticos à tela de login do CSA
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fill(new Ellipse2D.Double(w - 110, -35, 140, 140));
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new Ellipse2D.Double(-25, h - 55, 95, 95));

                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel titulo = new JLabel("Sistema de CRUD(CSA)");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 21));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        direita.setOpaque(false);

        btnBancoDados = new JButton("Banco de Dados");
        btnBancoDados.setFocusPainted(false);
        btnBancoDados.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBancoDados.setBackground(Color.WHITE);
        btnBancoDados.setForeground(TEAL_DARK);
        btnBancoDados.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btnBancoDados.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBancoDados.addActionListener(e -> abrirDialogoConexaoMySql());

        direita.add(btnBancoDados);

        header.add(titulo, BorderLayout.WEST);
        header.add(direita, BorderLayout.EAST);
        return header;
    }

    private void abrirDialogoConexaoMySql() {
        dao.verificarOuInicializarBanco();
        if (dao.isMySqlOnline()) {
            recarregarTudo();
            JOptionPane.showMessageDialog(this,
                    "Banco de Dados conectado e sincronizado!",
                    "Banco de Dados",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField txtUser = new JTextField(dao.getDbUser(), 16);
        JPasswordField txtPass = new JPasswordField(16);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Informe o usuário e a senha do seu banco de dados local:"));
        form.add(new JLabel("Usuário:"));
        form.add(txtUser);
        form.add(new JLabel("Senha:"));
        form.add(txtPass);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Conectar ao Banco de Dados",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            dao.salvarCredenciais(txtUser.getText(), new String(txtPass.getPassword()));
            dao.verificarOuInicializarBanco();
            recarregarTudo();
            if (dao.isMySqlOnline()) {
                JOptionPane.showMessageDialog(this,
                        "Conexão realizada com sucesso!",
                        "Banco de Dados",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Não foi possível conectar. Verifique a senha informada.",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void atualizarBotaoBanco() {
        if (btnBancoDados == null) return;
        if (dao.isMySqlOnline()) {
            btnBancoDados.setText("● Banco de Dados Conectado");
            btnBancoDados.setBackground(TEAL_LIGHT);
            btnBancoDados.setForeground(TEAL_DARK);
        } else {
            btnBancoDados.setText("● Banco de Dados");
            btnBancoDados.setBackground(Color.WHITE);
            btnBancoDados.setForeground(TEAL_DARK);
        }
    }

    // =========================================================================
    // ABA 1: FORMULÁRIO DE CADASTROS
    // =========================================================================
    private JPanel criarPainelFormularioCrud() {
        JPanel container = new JPanel(new BorderLayout(0, 8));
        container.setBackground(COR_FUNDO);
        container.setBorder(new EmptyBorder(8, 4, 4, 4));

        JTabbedPane subAbasCrud = new JTabbedPane();
        subAbasCrud.setFont(new Font("SansSerif", Font.BOLD, 13));
        subAbasCrud.setBackground(COR_SURFACE);
        subAbasCrud.setForeground(TEXTO_SECUNDARIO);

        subAbasCrud.addTab("  Instituições  ", criarSubPainelInstituicao());
        subAbasCrud.addTab("  Professores  ", criarSubPainelProfessor());
        subAbasCrud.addTab("  Alunos  ", criarSubPainelAluno());
        subAbasCrud.addTab("  Pictogramas  ", criarSubPainelPictograma());

        container.add(subAbasCrud, BorderLayout.CENTER);
        return container;
    }

    // -------------------------------------------------------------------------
    // SUB-ABA 1.1: INSTITUIÇÕES
    // -------------------------------------------------------------------------
    private JPanel criarSubPainelInstituicao() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COR_SURFACE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel form = criarBlocoFormulario("Cadastro de Instituição");

        txtInstCnpj = criarCampoTexto(16);
        txtInstNome = criarCampoTexto(28);
        txtInstMunicipio = criarCampoTexto(18);

        adicionarCampoGrid(form, 0, 0, "CNPJ:", txtInstCnpj);
        adicionarCampoGrid(form, 0, 2, "Nome da Instituição:", txtInstNome);
        adicionarCampoGrid(form, 1, 0, "Município:", txtInstMunicipio);

        JPanel botoes = criarBarraBotoesCrud(
                e -> acaoInserirInstituicao(),
                e -> acaoAtualizarInstituicao(),
                e -> acaoExcluirInstituicao(),
                e -> limparCamposInstituicao()
        );
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 8, 8, 8);
        form.add(botoes, gbc);

        modelInst = new DefaultTableModel(new Object[]{"CNPJ", "Nome da Instituição", "Município"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblInst = criarTabelaEstilizada(modelInst);
        tblInst.getSelectionModel().addListSelectionListener(e -> {
            int row = tblInst.getSelectedRow();
            if (row >= 0) {
                txtInstCnpj.setText(String.valueOf(modelInst.getValueAt(row, 0)));
                txtInstNome.setText(String.valueOf(modelInst.getValueAt(row, 1)));
                txtInstMunicipio.setText(String.valueOf(modelInst.getValueAt(row, 2)));
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(criarScrollTabela(tblInst), BorderLayout.CENTER);
        return panel;
    }

    private void acaoInserirInstituicao() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            long cnpj = Long.parseLong(txtInstCnpj.getText().replaceAll("\\D", ""));
            String nome = txtInstNome.getText().trim();
            String mun = txtInstMunicipio.getText().trim();
            dao.inserirInstituicao(cnpj, nome, mun);
            recarregarTudo();
            limparCamposInstituicao();
            JOptionPane.showMessageDialog(this, "Instituição cadastrada com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe apenas números válidos no CNPJ.", "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (DadosInvalidosException ex) {
            JOptionPane.showMessageDialog(this, "Dados inválidos: " + ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro de persistência [" + ex.getCodigoErro() + "]: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível cadastrar a instituição: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void acaoAtualizarInstituicao() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            long cnpj = Long.parseLong(txtInstCnpj.getText().replaceAll("\\D", ""));
            String nome = txtInstNome.getText().trim();
            String mun = txtInstMunicipio.getText().trim();
            dao.atualizarInstituicao(cnpj, nome, mun);
            recarregarTudo();
            JOptionPane.showMessageDialog(this, "Dados da instituição atualizados com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Selecione uma instituição válida na lista para salvar alterações.", "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (DadosInvalidosException ex) {
            JOptionPane.showMessageDialog(this, "Dados inválidos: " + ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        } catch (EntidadeNaoEncontradaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Não Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro de persistência [" + ex.getCodigoErro() + "]: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível atualizar a instituição: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void acaoExcluirInstituicao() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            long cnpj = Long.parseLong(txtInstCnpj.getText().replaceAll("\\D", ""));
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir esta instituição?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dao.excluirInstituicao(cnpj);
                recarregarTudo();
                limparCamposInstituicao();
                JOptionPane.showMessageDialog(this, "Instituição excluída com sucesso!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Selecione uma instituição na lista para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (DadosInvalidosException | EntidadeNaoEncontradaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro de persistência [" + ex.getCodigoErro() + "]: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível excluir a instituição: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void limparCamposInstituicao() {
        txtInstCnpj.setText("");
        txtInstNome.setText("");
        txtInstMunicipio.setText("");
        tblInst.clearSelection();
    }

    // -------------------------------------------------------------------------
    // SUB-ABA 1.2: PROFESSORES
    // -------------------------------------------------------------------------
    private JPanel criarSubPainelProfessor() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COR_SURFACE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel form = criarBlocoFormulario("Cadastro de Professor");

        txtProfNome = criarCampoTexto(20);
        txtProfEmail = criarCampoTexto(20);
        txtProfMatricula = criarCampoTexto(14);
        txtProfFuncao = criarCampoTexto(18);
        txtProfCargo = criarCampoTexto(18);
        cbProfInstituicao = new JComboBox<>();
        estilizarCombo(cbProfInstituicao);
        cbProfTurma = new JComboBox<>(new String[]{"3A", "3B", "4A", "4B", "5A"});
        cbProfTurma.setEditable(true);
        estilizarCombo(cbProfTurma);

        adicionarCampoGrid(form, 0, 0, "Nome Completo:", txtProfNome);
        adicionarCampoGrid(form, 0, 2, "E-mail:", txtProfEmail);
        adicionarCampoGrid(form, 0, 4, "Matrícula:", txtProfMatricula);
        adicionarCampoGrid(form, 1, 0, "Função:", txtProfFuncao);
        adicionarCampoGrid(form, 1, 2, "Cargo:", txtProfCargo);
        adicionarCampoGrid(form, 1, 4, "Turma:", cbProfTurma);
        adicionarCampoGrid(form, 2, 0, "Instituição:", cbProfInstituicao);

        JPanel botoes = criarBarraBotoesCrud(
                e -> acaoInserirProfessor(),
                e -> acaoAtualizarProfessor(),
                e -> acaoExcluirProfessor(),
                e -> limparCamposProfessor()
        );
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 8, 6, 8);
        form.add(botoes, gbc);

        modelProf = new DefaultTableModel(new Object[]{
                "Código", "Nome", "E-mail", "Matrícula", "Função", "Cargo", "CNPJ", "Instituição", "Turma"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProf = criarTabelaEstilizada(modelProf);
        tblProf.getSelectionModel().addListSelectionListener(e -> {
            int row = tblProf.getSelectedRow();
            if (row >= 0) {
                profIdSelecionado = String.valueOf(modelProf.getValueAt(row, 0));
                txtProfNome.setText(String.valueOf(modelProf.getValueAt(row, 1)));
                txtProfEmail.setText(String.valueOf(modelProf.getValueAt(row, 2)));
                txtProfMatricula.setText(String.valueOf(modelProf.getValueAt(row, 3)));
                txtProfFuncao.setText(String.valueOf(modelProf.getValueAt(row, 4)));
                txtProfCargo.setText(String.valueOf(modelProf.getValueAt(row, 5)));
                long cnpj = Long.parseLong(String.valueOf(modelProf.getValueAt(row, 6)));
                selecionarInstituicaoCombo(cbProfInstituicao, cnpj);
                cbProfTurma.setSelectedItem(String.valueOf(modelProf.getValueAt(row, 8)));
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(criarScrollTabela(tblProf), BorderLayout.CENTER);
        return panel;
    }

    private void acaoInserirProfessor() {
        try {
            String nome = txtProfNome.getText().trim();
            String email = txtProfEmail.getText().trim();
            String mat = txtProfMatricula.getText().trim();
            String funcao = txtProfFuncao.getText().trim();
            String cargo = txtProfCargo.getText().trim();
            InstituicaoItem inst = (InstituicaoItem) cbProfInstituicao.getSelectedItem();
            String turma = cbProfTurma.getSelectedItem() != null ? cbProfTurma.getSelectedItem().toString().trim() : "3A";

            if (nome.isEmpty() || email.isEmpty() || mat.isEmpty() || inst == null) {
                JOptionPane.showMessageDialog(this, "Preencha Nome, E-mail, Matrícula e selecione a Instituição.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (funcao.isEmpty()) funcao = "Professor(a) de AEE";
            if (cargo.isEmpty()) cargo = "Docente Educação Especial";

            dao.inserirProfessor(nome, email, mat, funcao, cargo, inst.cnpj, turma);
            recarregarTudo();
            limparCamposProfessor();
            JOptionPane.showMessageDialog(this, "Professor cadastrado com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível cadastrar o professor: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoAtualizarProfessor() {
        try {
            int id = Integer.parseInt(profIdSelecionado.trim());
            String nome = txtProfNome.getText().trim();
            String email = txtProfEmail.getText().trim();
            String mat = txtProfMatricula.getText().trim();
            String funcao = txtProfFuncao.getText().trim();
            String cargo = txtProfCargo.getText().trim();
            InstituicaoItem inst = (InstituicaoItem) cbProfInstituicao.getSelectedItem();
            String turma = cbProfTurma.getSelectedItem() != null ? cbProfTurma.getSelectedItem().toString().trim() : "3A";

            dao.atualizarProfessor(id, nome, email, mat, funcao, cargo, inst != null ? inst.cnpj : 12345678000199L, turma);
            recarregarTudo();
            JOptionPane.showMessageDialog(this, "Dados do professor atualizados com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um professor na lista para salvar alterações.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoExcluirProfessor() {
        try {
            int id = Integer.parseInt(profIdSelecionado.trim());
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir o professor " + txtProfNome.getText() + "?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dao.excluirProfessor(id);
                recarregarTudo();
                limparCamposProfessor();
                JOptionPane.showMessageDialog(this, "Professor excluído com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um professor na lista para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limparCamposProfessor() {
        profIdSelecionado = "";
        txtProfNome.setText("");
        txtProfEmail.setText("");
        txtProfMatricula.setText("");
        txtProfFuncao.setText("");
        txtProfCargo.setText("");
        tblProf.clearSelection();
    }

    // -------------------------------------------------------------------------
    // SUB-ABA 1.3: ALUNOS
    // -------------------------------------------------------------------------
    private JPanel criarSubPainelAluno() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COR_SURFACE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel form = criarBlocoFormulario("Cadastro de Aluno");

        txtAlunoNome = criarCampoTexto(20);
        txtAlunoMatricula = criarCampoTexto(14);
        cbAlunoNivel = new JComboBox<>(new String[]{
                "TEA Nível 1 — Suporte Leve",
                "TEA Nível 2 — Suporte Moderado",
                "TEA Nível 3 — Suporte Substancial",
                "Paralisia Cerebral — Comprometimento Motor",
                "Síndrome de Down — Leve"
        });
        cbAlunoNivel.setEditable(true);
        estilizarCombo(cbAlunoNivel);

        cbAlunoTurma = new JComboBox<>(new String[]{"3A", "3B", "4A"});
        cbAlunoTurma.setEditable(true);
        estilizarCombo(cbAlunoTurma);

        txtAlunoEmail = criarCampoTexto(18);
        cbAlunoStatus = new JComboBox<>(new String[]{"Ativo", "Pendente", "Inativo"});
        estilizarCombo(cbAlunoStatus);

        adicionarCampoGrid(form, 0, 0, "Nome do Aluno:", txtAlunoNome);
        adicionarCampoGrid(form, 0, 2, "Matrícula:", txtAlunoMatricula);
        adicionarCampoGrid(form, 0, 4, "Turma:", cbAlunoTurma);
        adicionarCampoGrid(form, 1, 0, "Perfil / Nível de Suporte:", cbAlunoNivel);
        adicionarCampoGrid(form, 1, 2, "E-mail:", txtAlunoEmail);
        adicionarCampoGrid(form, 1, 4, "Situação:", cbAlunoStatus);

        JPanel botoes = criarBarraBotoesCrud(
                e -> acaoInserirAluno(),
                e -> acaoAtualizarAluno(),
                e -> acaoExcluirAluno(),
                e -> limparCamposAluno()
        );
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 8, 4, 8);
        form.add(botoes, gbc);

        modelAluno = new DefaultTableModel(new Object[]{
                "Código", "Nome do Aluno", "Matrícula", "Perfil / Nível de Suporte", "Turma", "Turno", "E-mail", "Situação"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAluno = criarTabelaEstilizada(modelAluno);
        tblAluno.getSelectionModel().addListSelectionListener(e -> {
            int row = tblAluno.getSelectedRow();
            if (row >= 0) {
                alunoIdSelecionado = String.valueOf(modelAluno.getValueAt(row, 0));
                txtAlunoNome.setText(String.valueOf(modelAluno.getValueAt(row, 1)));
                txtAlunoMatricula.setText(String.valueOf(modelAluno.getValueAt(row, 2)));
                cbAlunoNivel.setSelectedItem(String.valueOf(modelAluno.getValueAt(row, 3)));
                cbAlunoTurma.setSelectedItem(String.valueOf(modelAluno.getValueAt(row, 4)));
                txtAlunoEmail.setText(String.valueOf(modelAluno.getValueAt(row, 6)));
                cbAlunoStatus.setSelectedItem(String.valueOf(modelAluno.getValueAt(row, 7)));
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(criarScrollTabela(tblAluno), BorderLayout.CENTER);
        return panel;
    }

    private void acaoInserirAluno() {
        try {
            String nome = txtAlunoNome.getText().trim();
            String mat = txtAlunoMatricula.getText().trim();
            String nivel = cbAlunoNivel.getSelectedItem() != null ? cbAlunoNivel.getSelectedItem().toString().trim() : "";
            String turma = cbAlunoTurma.getSelectedItem() != null ? cbAlunoTurma.getSelectedItem().toString().trim() : "3A";
            String email = txtAlunoEmail.getText().trim();
            String status = cbAlunoStatus.getSelectedItem() != null ? cbAlunoStatus.getSelectedItem().toString() : "Ativo";

            if (nome.isEmpty() || mat.isEmpty() || nivel.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha Nome, Matrícula e Perfil do aluno.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.inserirAluno(nome, mat, nivel, turma, email, status);
            recarregarTudo();
            limparCamposAluno();
            JOptionPane.showMessageDialog(this, "Aluno cadastrado com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível cadastrar o aluno: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoAtualizarAluno() {
        try {
            int id = Integer.parseInt(alunoIdSelecionado.trim());
            String nome = txtAlunoNome.getText().trim();
            String mat = txtAlunoMatricula.getText().trim();
            String nivel = cbAlunoNivel.getSelectedItem() != null ? cbAlunoNivel.getSelectedItem().toString().trim() : "";
            String turma = cbAlunoTurma.getSelectedItem() != null ? cbAlunoTurma.getSelectedItem().toString().trim() : "3A";
            String email = txtAlunoEmail.getText().trim();
            String status = cbAlunoStatus.getSelectedItem() != null ? cbAlunoStatus.getSelectedItem().toString() : "Ativo";

            dao.atualizarAluno(id, nome, mat, nivel, turma, email, status);
            recarregarTudo();
            JOptionPane.showMessageDialog(this, "Dados do aluno atualizados com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na lista para salvar alterações.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoExcluirAluno() {
        try {
            int id = Integer.parseInt(alunoIdSelecionado.trim());
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir o aluno " + txtAlunoNome.getText() + "?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dao.excluirAluno(id);
                recarregarTudo();
                limparCamposAluno();
                JOptionPane.showMessageDialog(this, "Aluno excluído com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na lista para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limparCamposAluno() {
        alunoIdSelecionado = "";
        txtAlunoNome.setText("");
        txtAlunoMatricula.setText("");
        txtAlunoEmail.setText("");
        tblAluno.clearSelection();
    }

    // -------------------------------------------------------------------------
    // SUB-ABA 1.4: PICTOGRAMAS
    // -------------------------------------------------------------------------
    private JPanel criarSubPainelPictograma() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COR_SURFACE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel form = criarBlocoFormulario("Cadastro de Pictograma");

        txtPicNome = criarCampoTexto(18);
        cbPicCategoria = new JComboBox<>(new String[]{
                "Comunicação",
                "Conjunto de Letras",
                "Vogais",
                "Consoantes",
                "Vogais Acentuadas",
                "Sinais de Pontuação",
                "Caracteres Especiais",
                "Números",
                "Cores",
                "Frutas",
                "Legumes",
                "Animais"
        });
        cbPicCategoria.setEditable(true);
        estilizarCombo(cbPicCategoria);
        txtPicDescricao = criarCampoTexto(22);
        txtPicTextoAudio = criarCampoTexto(20);
        txtPicUrl = criarCampoTexto(22);
        chkPicAtiva = new JCheckBox("Disponível nas Pranchas", true);
        chkPicAtiva.setOpaque(false);
        chkPicAtiva.setForeground(TEXTO_SECUNDARIO);
        chkPicAtiva.setFont(new Font("SansSerif", Font.BOLD, 12));

        adicionarCampoGrid(form, 0, 0, "Nome do Pictograma:", txtPicNome);
        adicionarCampoGrid(form, 0, 2, "Categoria:", cbPicCategoria);
        adicionarCampoGrid(form, 0, 4, "Frase Falada:", txtPicTextoAudio);
        adicionarCampoGrid(form, 1, 0, "Descrição:", txtPicDescricao);
        adicionarCampoGrid(form, 1, 2, "Link da Imagem:", txtPicUrl);
        adicionarCampoGrid(form, 1, 4, "Visibilidade:", chkPicAtiva);

        JPanel botoes = criarBarraBotoesCrud(
                e -> acaoInserirPictograma(),
                e -> acaoAtualizarPictograma(),
                e -> acaoExcluirPictograma(),
                e -> limparCamposPictograma()
        );
        JButton btnVerImagem = criarBotaoGradiente("Ver Imagem", TEAL_MAIN, TEAL_DARK);
        btnVerImagem.addActionListener(e -> carregarPreviewPictograma(txtPicNome.getText().trim(), txtPicUrl.getText().trim()));
        botoes.add(btnVerImagem);

        JButton btnAbrirNavegador = criarBotaoGradiente("Abrir no Navegador", TEXTO_SUAVE, TEXTO_SECUNDARIO);
        btnAbrirNavegador.addActionListener(e -> {
            String u = txtPicUrl.getText().trim();
            if (!u.isEmpty() && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().browse(new URI(u));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Não foi possível abrir o link: " + ex.getMessage());
                }
            }
        });
        botoes.add(btnAbrirNavegador);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 8, 4, 8);
        form.add(botoes, gbc);

        // Card lateral de pré-visualização da imagem do Pictograma ARASAAC
        JPanel previewCard = new JPanel(new BorderLayout(4, 4));
        previewCard.setBackground(COR_SURFACE2);
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(TEAL_MID, 2, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        previewCard.setPreferredSize(new Dimension(170, 145));

        lblPicPreviewTitulo = new JLabel("Imagem do Pictograma", SwingConstants.CENTER);
        lblPicPreviewTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPicPreviewTitulo.setForeground(TEAL_DARK);

        lblPicPreview = new JLabel("Clique em um item", SwingConstants.CENTER);
        lblPicPreview.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblPicPreview.setForeground(TEXTO_SUAVE);
        lblPicPreview.setOpaque(true);
        lblPicPreview.setBackground(Color.WHITE);
        lblPicPreview.setBorder(new LineBorder(COR_BORDA, 1, true));

        previewCard.add(lblPicPreviewTitulo, BorderLayout.NORTH);
        previewCard.add(lblPicPreview, BorderLayout.CENTER);

        JPanel topoContainer = new JPanel(new BorderLayout(12, 0));
        topoContainer.setOpaque(false);
        topoContainer.add(form, BorderLayout.CENTER);
        topoContainer.add(previewCard, BorderLayout.EAST);

        modelPic = new DefaultTableModel(new Object[]{
                "Código", "Pictograma", "Categoria", "Descrição", "Frase Falada", "Link da Imagem", "Ativo"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPic = criarTabelaEstilizada(modelPic);
        tblPic.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblPic.getSelectedRow();
            if (row >= 0) {
                picIdSelecionado = String.valueOf(modelPic.getValueAt(row, 0));
                String nomePic = String.valueOf(modelPic.getValueAt(row, 1));
                String urlPic = String.valueOf(modelPic.getValueAt(row, 5));
                txtPicNome.setText(nomePic);
                cbPicCategoria.setSelectedItem(String.valueOf(modelPic.getValueAt(row, 2)));
                txtPicDescricao.setText(String.valueOf(modelPic.getValueAt(row, 3)));
                txtPicTextoAudio.setText(String.valueOf(modelPic.getValueAt(row, 4)));
                txtPicUrl.setText(urlPic);
                chkPicAtiva.setSelected("Sim".equalsIgnoreCase(String.valueOf(modelPic.getValueAt(row, 6))));
                carregarPreviewPictograma(nomePic, urlPic);
            }
        });

        panel.add(topoContainer, BorderLayout.NORTH);
        panel.add(criarScrollTabela(tblPic), BorderLayout.CENTER);
        return panel;
    }

    private void carregarPreviewPictograma(String nomePic, String urlStr) {
        if (lblPicPreview == null) return;
        lblPicPreviewTitulo.setText(nomePic == null || nomePic.isEmpty() ? "Imagem do Pictograma" : nomePic);
        if (urlStr == null || urlStr.isBlank()) {
            lblPicPreview.setIcon(null);
            lblPicPreview.setText("Sem link de imagem");
            return;
        }
        ImageIcon cached = cacheImagensPic.get(urlStr);
        if (cached != null) {
            lblPicPreview.setText("");
            lblPicPreview.setIcon(cached);
            return;
        }
        lblPicPreview.setIcon(null);
        lblPicPreview.setText("Carregando...");
        new Thread(() -> {
            try {
                URL url = new URI(urlStr.trim()).toURL();
                URLConnection conn = url.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                try (InputStream in = conn.getInputStream()) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) {
                        Image scaled = img.getScaledInstance(96, 96, Image.SCALE_SMOOTH);
                        ImageIcon icon = new ImageIcon(scaled);
                        cacheImagensPic.put(urlStr, icon);
                        SwingUtilities.invokeLater(() -> {
                            if (urlStr.equals(txtPicUrl.getText().trim())) {
                                lblPicPreview.setText("");
                                lblPicPreview.setIcon(icon);
                            }
                        });
                        return;
                    }
                }
            } catch (Exception ignored) {}
            SwingUtilities.invokeLater(() -> {
                lblPicPreview.setIcon(null);
                lblPicPreview.setText("Erro ao carregar");
            });
        }, "PicPreviewLoader").start();
    }

    private String lerCategoriaDigitada() {
        Object ed = cbPicCategoria.isEditable() && cbPicCategoria.getEditor() != null
                ? cbPicCategoria.getEditor().getItem()
                : null;
        if (ed != null && !ed.toString().trim().isEmpty()) {
            return ed.toString().trim();
        }
        return cbPicCategoria.getSelectedItem() != null
                ? cbPicCategoria.getSelectedItem().toString().trim()
                : "Necessidade";
    }

    private void acaoInserirPictograma() {
        try {
            String nome = txtPicNome.getText().trim();
            String cat = lerCategoriaDigitada();
            String desc = txtPicDescricao.getText().trim();
            String audio = txtPicTextoAudio.getText().trim();
            String url = txtPicUrl.getText().trim();
            boolean ativa = chkPicAtiva.isSelected();

            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome do pictograma.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (desc.isEmpty()) desc = nome;
            if (audio.isEmpty()) audio = nome;

            dao.inserirPictograma(nome, desc, url, cat, audio, ativa);
            recarregarTudo();
            limparCamposPictograma();
            JOptionPane.showMessageDialog(this, "Pictograma cadastrado com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível cadastrar o pictograma: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoAtualizarPictograma() {
        try {
            int id = Integer.parseInt(picIdSelecionado.trim());
            String nome = txtPicNome.getText().trim();
            String cat = lerCategoriaDigitada();
            String desc = txtPicDescricao.getText().trim();
            String audio = txtPicTextoAudio.getText().trim();
            String url = txtPicUrl.getText().trim();
            boolean ativa = chkPicAtiva.isSelected();

            dao.atualizarPictograma(id, nome, desc, url, cat, audio, ativa);
            recarregarTudo();
            JOptionPane.showMessageDialog(this, "Pictograma atualizado com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um pictograma na lista para salvar alterações.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoExcluirPictograma() {
        try {
            int id = Integer.parseInt(picIdSelecionado.trim());
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir o pictograma " + txtPicNome.getText() + "?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dao.excluirPictograma(id);
                recarregarTudo();
                limparCamposPictograma();
                JOptionPane.showMessageDialog(this, "Pictograma excluído com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Selecione um pictograma na lista para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limparCamposPictograma() {
        picIdSelecionado = "";
        txtPicNome.setText("");
        txtPicDescricao.setText("");
        txtPicTextoAudio.setText("");
        txtPicUrl.setText("");
        chkPicAtiva.setSelected(true);
        tblPic.clearSelection();
    }

    // =========================================================================
    // ABA 2: DASHBOARD SIMPLES (SEM JARGÃO TÉCNICO E COM CORES TEAL DO CSA)
    // =========================================================================
    private JPanel criarPainelDashboard() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(COR_FUNDO);
        root.setBorder(new EmptyBorder(10, 6, 6, 6));

        // 1. Topo: 4 Cards de Resumo + Barra de Filtro Direta
        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);

        JPanel gridCards = new JPanel(new GridLayout(1, 4, 14, 0));
        gridCards.setOpaque(false);

        lblKpiInstituicoes = new JLabel("0");
        lblKpiProfessores = new JLabel("0");
        lblKpiAlunos = new JLabel("0");
        lblKpiPictogramas = new JLabel("0");

        gridCards.add(criarCardKpi("Instituições", lblKpiInstituicoes));
        gridCards.add(criarCardKpi("Professores", lblKpiProfessores));
        gridCards.add(criarCardKpi("Alunos", lblKpiAlunos));
        gridCards.add(criarCardKpi("Pictogramas", lblKpiPictogramas));

        // Barra de Filtro Limpa
        JPanel formFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        formFiltro.setBackground(COR_SURFACE);
        formFiltro.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                "Pesquisar Acompanhamento de Alunos e Turmas",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), TEAL_DARK));

        cbDashboardInstituicao = new JComboBox<>();
        estilizarCombo(cbDashboardInstituicao);

        cbDashboardTurno = new JComboBox<>(new String[]{"Todos", "Matutino", "Vespertino"});
        estilizarCombo(cbDashboardTurno);

        txtDashboardBusca = criarCampoTexto(18);

        JButton btnConsultar = criarBotaoGradiente("Pesquisar", TEAL_MAIN, TEAL_DARK);
        btnConsultar.addActionListener(e -> atualizarDashboardCompleto());

        JButton btnLimpar = criarBotaoGradiente("Limpar", TEXTO_SUAVE, TEXTO_SECUNDARIO);
        btnLimpar.addActionListener(e -> {
            if (cbDashboardInstituicao.getItemCount() > 0) cbDashboardInstituicao.setSelectedIndex(0);
            cbDashboardTurno.setSelectedIndex(0);
            txtDashboardBusca.setText("");
            atualizarDashboardCompleto();
        });

        cbDashboardInstituicao.addActionListener(e -> atualizarDashboardCompleto());
        cbDashboardTurno.addActionListener(e -> atualizarDashboardCompleto());

        formFiltro.add(criarLabelCampo("Instituição:"));
        formFiltro.add(cbDashboardInstituicao);
        formFiltro.add(criarLabelCampo("Turno:"));
        formFiltro.add(cbDashboardTurno);
        formFiltro.add(criarLabelCampo("Nome ou Matrícula:"));
        formFiltro.add(txtDashboardBusca);
        formFiltro.add(btnConsultar);
        formFiltro.add(btnLimpar);

        topo.add(gridCards, BorderLayout.NORTH);
        topo.add(formFiltro, BorderLayout.SOUTH);

        // 2. Centro: Tabela de Acompanhamento + Gráfico de Barras no tom Azul-Esverdeado
        JSplitPane splitCentro = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitCentro.setResizeWeight(0.68);
        splitCentro.setBorder(null);
        splitCentro.setOpaque(false);

        modelDashboard = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDashboard = criarTabelaEstilizada(modelDashboard);
        JPanel painelTabela = new JPanel(new BorderLayout());
        painelTabela.setBackground(COR_SURFACE);
        painelTabela.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                "Alunos, Turmas, Professores e Instituições",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), TEAL_DARK));
        painelTabela.add(criarScrollTabela(tblDashboard), BorderLayout.CENTER);

        painelGrafico = new GraficoBarrasPanel();
        painelGrafico.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                "Alunos por Turma e Instituição",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), TEAL_DARK));

        splitCentro.setLeftComponent(painelTabela);
        splitCentro.setRightComponent(painelGrafico);

        root.add(topo, BorderLayout.NORTH);
        root.add(splitCentro, BorderLayout.CENTER);
        return root;
    }

    private JPanel criarCardKpi(String titulo, JLabel lblValor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(COR_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, TEAL_MAIN),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTit = new JLabel(titulo.toUpperCase());
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTit.setForeground(TEXTO_SUAVE);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblValor.setForeground(TEAL_DARK);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // SINCRONIZAÇÃO DE DADOS
    // =========================================================================
    private void recarregarTudo() {
        atualizarBotaoBanco();

        // 1. Instituições
        List<Instituicao> instituicoes = dao.listarInstituicoes();
        modelInst.setRowCount(0);
        cbProfInstituicao.removeAllItems();
        cbDashboardInstituicao.removeAllItems();
        cbDashboardInstituicao.addItem(new InstituicaoItem(0L, "Todas as Instituições"));

        for (Instituicao i : instituicoes) {
            modelInst.addRow(new Object[]{i.getCnpj(), i.getNomeInstituicao(), i.getMunicipio()});
            InstituicaoItem item = new InstituicaoItem(i.getCnpj(), i.getNomeInstituicao() + " (" + i.getMunicipio() + ")");
            cbProfInstituicao.addItem(item);
            cbDashboardInstituicao.addItem(item);
        }

        // 2. Professores
        List<ProfessorRegistro> profs = dao.listarProfessores();
        modelProf.setRowCount(0);
        for (ProfessorRegistro p : profs) {
            modelProf.addRow(new Object[]{
                    p.id, p.nome, p.email, p.matricula, p.funcao, p.cargo, p.cnpjInstituicao, p.nomeInstituicao, p.turmaCodigo
            });
        }

        // 3. Alunos
        List<AlunoRegistro> alunos = dao.listarAlunos();
        modelAluno.setRowCount(0);
        for (AlunoRegistro a : alunos) {
            modelAluno.addRow(new Object[]{
                    a.id, a.nome, a.matricula, a.nivelCognitivo, a.codigoTurma, a.turno, a.email, a.statusAcesso
            });
        }

        // 4. Pictogramas
        List<PictogramaRegistro> pics = dao.listarPictogramas();
        modelPic.setRowCount(0);
        for (PictogramaRegistro pic : pics) {
            modelPic.addRow(new Object[]{
                    pic.id, pic.nome, pic.nomeCategoria, pic.descricao, pic.textoAudio, pic.urlPict, pic.ativa ? "Sim" : "Não"
            });
        }
        if (modelPic.getRowCount() > 0 && tblPic.getSelectedRow() < 0) {
            tblPic.setRowSelectionInterval(0, 0);
        }

        atualizarDashboardCompleto();
    }

    private void atualizarDashboardCompleto() {
        if (lblKpiInstituicoes == null) return;

        int[] kpis = dao.obterContadoresResumoDashboard();
        lblKpiInstituicoes.setText(String.valueOf(kpis[0]));
        lblKpiProfessores.setText(String.valueOf(kpis[1]));
        lblKpiAlunos.setText(String.valueOf(kpis[2]));
        lblKpiPictogramas.setText(String.valueOf(kpis[3]));

        InstituicaoItem instSel = (InstituicaoItem) cbDashboardInstituicao.getSelectedItem();
        Long filtroCnpj = (instSel != null && instSel.cnpj > 0) ? instSel.cnpj : null;
        String filtroTurno = cbDashboardTurno.getSelectedItem() != null ? cbDashboardTurno.getSelectedItem().toString() : "Todos";
        String busca = txtDashboardBusca != null ? txtDashboardBusca.getText().trim() : "";

        ResultadoConsultaSql resultado = dao.executarConsultaDashboardAlunosTurmasProfessores(filtroCnpj, filtroTurno, busca);

        modelDashboard.setColumnIdentifiers(resultado.colunas.toArray());
        modelDashboard.setRowCount(0);
        for (Object[] linha : resultado.linhas) {
            modelDashboard.addRow(linha);
        }

        painelGrafico.setDados(resultado.resumoGrafico);
    }

    // =========================================================================
    // COMPONENTES AUXILIARES COM ESTILO DO APP CSA
    // =========================================================================
    private JPanel criarBlocoFormulario(String titulo) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COR_SURFACE2);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(COR_BORDA, 1),
                        titulo,
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), TEAL_DARK),
                new EmptyBorder(4, 6, 4, 6)
        ));
        return form;
    }

    private JTextField criarCampoTexto(int colunas) {
        JTextField txt = new JTextField(colunas);
        txt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txt.setForeground(TEXTO_PRINCIPAL);
        txt.setBackground(COR_SURFACE);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return txt;
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(COR_SURFACE);
        combo.setForeground(TEXTO_PRINCIPAL);
    }

    private JLabel criarLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXTO_SECUNDARIO);
        return lbl;
    }

    private void adicionarCampoGrid(JPanel panel, int linha, int colBase, String labelText, JComponent comp) {
        GridBagConstraints gbcLbl = new GridBagConstraints();
        gbcLbl.gridx = colBase;
        gbcLbl.gridy = linha;
        gbcLbl.anchor = GridBagConstraints.EAST;
        gbcLbl.insets = new Insets(6, 8, 6, 4);
        panel.add(criarLabelCampo(labelText), gbcLbl);

        GridBagConstraints gbcComp = new GridBagConstraints();
        gbcComp.gridx = colBase + 1;
        gbcComp.gridy = linha;
        gbcComp.fill = GridBagConstraints.HORIZONTAL;
        gbcComp.weightx = 1.0;
        gbcComp.insets = new Insets(6, 4, 6, 10);
        panel.add(comp, gbcComp);
    }

    private JPanel criarBarraBotoesCrud(java.awt.event.ActionListener onInsert,
                                        java.awt.event.ActionListener onUpdate,
                                        java.awt.event.ActionListener onDelete,
                                        java.awt.event.ActionListener onClear) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);

        JButton btnIns = criarBotaoGradiente("Cadastrar", TEAL_MAIN, TEAL_DARK);
        btnIns.addActionListener(onInsert);

        JButton btnUpd = criarBotaoGradiente("Salvar Alterações", new Color(20, 184, 166), TEAL_MAIN);
        btnUpd.addActionListener(onUpdate);

        JButton btnDel = criarBotaoGradiente("Excluir", COR_EXCLUIR, new Color(190, 18, 60));
        btnDel.addActionListener(onDelete);

        JButton btnClr = criarBotaoGradiente("Limpar", TEXTO_SUAVE, TEXTO_SECUNDARIO);
        btnClr.addActionListener(onClear);

        bar.add(btnIns);
        bar.add(btnUpd);
        bar.add(btnDel);
        bar.add(btnClr);
        return bar;
    }

    private JButton criarBotaoGradiente(String texto, Color corInicio, Color corFim) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, corInicio, getWidth(), getHeight(), corFim);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTable criarTabelaEstilizada(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXTO_SECUNDARIO);
        table.setSelectionBackground(TEAL_LIGHT);
        table.setSelectionForeground(TEAL_DARK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(COR_BORDA);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(TEAL_LIGHT);
        header.setForeground(TEAL_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(TEAL_LIGHT);
                    c.setForeground(TEAL_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? COR_SURFACE : COR_SURFACE2);
                    c.setForeground(TEXTO_SECUNDARIO);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        return table;
    }

    private JScrollPane criarScrollTabela(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(COR_SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(COR_BORDA, 1));
        return scroll;
    }

    private void selecionarInstituicaoCombo(JComboBox<InstituicaoItem> combo, long cnpj) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            InstituicaoItem item = combo.getItemAt(i);
            if (item != null && item.cnpj == cnpj) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    /**
     * Painel gráfico customizado em tons azul-esverdeados (Teal) alinhado ao aplicativo CSA.
     */
    private static class GraficoBarrasPanel extends JPanel {
        private Map<String, Integer> dados = new LinkedHashMap<>();

        GraficoBarrasPanel() {
            setBackground(COR_SURFACE);
            setPreferredSize(new Dimension(350, 260));
        }

        void setDados(Map<String, Integer> novosDados) {
            this.dados = novosDados != null ? novosDados : new LinkedHashMap<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (dados.isEmpty()) {
                g2.setColor(TEXTO_SUAVE);
                g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
                g2.drawString("Nenhum registro encontrado.", 20, h / 2);
                g2.dispose();
                return;
            }

            int maxVal = dados.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            if (maxVal <= 0) maxVal = 1;

            int y = 40;
            int barHeight = 20;
            int maxBarWidth = Math.max(80, w - 50);

            int idx = 0;
            for (Map.Entry<String, Integer> entry : dados.entrySet()) {
                if (y + barHeight + 25 > h) break;
                String rotulo = entry.getKey();
                if (rotulo.length() > 40) rotulo = rotulo.substring(0, 40) + "...";
                int valor = entry.getValue();

                g2.setColor(TEXTO_SECUNDARIO);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString(rotulo + " (" + valor + ")", 18, y);

                y += 6;
                g2.setColor(COR_SURFACE2);
                g2.fillRoundRect(18, y, maxBarWidth, barHeight, 12, 12);
                g2.setColor(COR_BORDA);
                g2.drawRoundRect(18, y, maxBarWidth, barHeight, 12, 12);

                int preenchido = (int) Math.round((valor / (double) maxVal) * maxBarWidth);
                GradientPaint gp = new GradientPaint(18, y, TEAL_MAIN, 18 + Math.max(preenchido, 12), y, TEAL_DARK);
                g2.setPaint(gp);
                g2.fillRoundRect(18, y, Math.max(preenchido, 8), barHeight, 12, 12);

                y += barHeight + 22;
                idx++;
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            CsaDesktopApp app = new CsaDesktopApp();
            app.setAlwaysOnTop(true);
            app.setVisible(true);
            app.setExtendedState(JFrame.NORMAL);
            app.toFront();
            app.requestFocus();
            Timer t = new Timer(1200, e -> app.setAlwaysOnTop(false));
            t.setRepeats(false);
            t.start();
        });
    }
}
