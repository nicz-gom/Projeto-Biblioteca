package util;

import database.DAOException;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Utilitarios comuns das telas Swing. */
public final class Telas {

    private Telas() {
    }

    /** Executa uma acao da tela e mostra mensagens de erro amigaveis. */
    public static void executar(Component pai, Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (DAOException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(pai, "Erro inesperado: " + e.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void informar(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static DefaultTableModel modeloSomenteLeitura(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static JTable tabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    /** Valor da coluna 0 (ID) da linha selecionada, ou null. */
    public static Long idSelecionado(JTable tabela) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return null;
        }
        return (Long) tabela.getModel().getValueAt(tabela.convertRowIndexToModel(linha), 0);
    }

    public static GridBagConstraints posicao(int coluna, int linha, double peso) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = coluna;
        c.gridy = linha;
        c.weightx = peso;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 6, 4, 6);
        return c;
    }
}
