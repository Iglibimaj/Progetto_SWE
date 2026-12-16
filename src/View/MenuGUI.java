package View;

import Controller.BancaController;
import Controller.PagamentiController;
import Controller.PagamentiOperations;
import DAO.BancaRepository;
import Model.Conto;
import Model.Movimenti;
import Model.Transazione;
import Model.Ricarica_Telefonica;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class MenuGUI extends JFrame {
    public MenuGUI(BancaController bancaController) {
        super("Brio-Pay - Accesso");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 320));
        setSize(520, 320);
        setLocationRelativeTo(null);
        setContentPane(creaAccesso(bancaController));
    }

    public MenuGUI(Conto conto, Movimenti movimenti, String email, String cellulare,
                   PagamentiOperations pagamentiListener) {
        super("Brio-Pay");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 360));
        setSize(900, 600);
        setLocationRelativeTo(null);

        mostraMenu(conto, movimenti, email, cellulare, pagamentiListener);
    }

    private JPanel creaAccesso(BancaController bancaController) {
        JPanel accesso = new JPanel(new GridBagLayout());
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();

        JButton accedi = new JButton("Accedi");
        accedi.addActionListener(event -> {
            String passwordInserita = new String(password.getPassword());
            try {
                Optional<BancaRepository.DatiAvvio> risultato =
                        bancaController.autentica(email.getText().trim(), passwordInserita);
                if (risultato.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            this, "Email o password non corretti.",
                            "Accesso non riuscito", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                BancaRepository.DatiAvvio dati = risultato.get();
                PagamentiController pagamenti = new PagamentiController(
                        bancaController, dati.conto(), dati.movimenti());
                mostraMenu(dati.conto(), dati.movimenti(), dati.email(), dati.cellulare(), pagamenti);
                setTitle("Brio-Pay");
                setMinimumSize(new Dimension(560, 360));
                setSize(900, 600);
                setLocationRelativeTo(null);
            } catch (SQLException | IllegalStateException errore) {
                JOptionPane.showMessageDialog(
                        this,
                        "Impossibile accedere: " + errore.getMessage()
                                + "\nVerifica la connessione al database e le credenziali.",
                        "Errore di accesso", JOptionPane.ERROR_MESSAGE);
            } finally {
                password.setText("");
            }
        });

        email.setPreferredSize(new Dimension(280, 32));
        password.setPreferredSize(new Dimension(280, 32));
        JPanel campi = new JPanel(new GridBagLayout());
        aggiungiRigaAccesso(campi, "Email", email, 0);
        aggiungiRigaAccesso(campi, "Password", password, 1);
        JPanel contenitore = new JPanel(new BorderLayout(0, 16));
        contenitore.setBorder(BorderFactory.createEmptyBorder(32, 52, 32, 52));
        contenitore.add(campi, BorderLayout.CENTER);
        JPanel pulsante = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pulsante.add(accedi);
        contenitore.add(pulsante, BorderLayout.SOUTH);
        accesso.add(contenitore);
        return accesso;
    }

    private void aggiungiRigaAccesso(JPanel pannello, String etichetta,
                                     JTextField campo, int riga) {
        GridBagConstraints vincoliEtichetta = new GridBagConstraints();
        vincoliEtichetta.gridx = 0;
        vincoliEtichetta.gridy = riga;
        vincoliEtichetta.anchor = GridBagConstraints.LINE_START;
        vincoliEtichetta.insets = new Insets(0, 0, 14, 16);
        pannello.add(new JLabel(etichetta), vincoliEtichetta);

        GridBagConstraints vincoliCampo = new GridBagConstraints();
        vincoliCampo.gridx = 1;
        vincoliCampo.gridy = riga;
        vincoliCampo.fill = GridBagConstraints.HORIZONTAL;
        vincoliCampo.weightx = 1;
        vincoliCampo.insets = new Insets(0, 0, 14, 0);
        pannello.add(campo, vincoliCampo);
    }

    private void mostraMenu(Conto conto, Movimenti movimenti, String email, String cellulare,
                            PagamentiOperations pagamentiListener) {
        HomePanel home = new HomePanel(conto, movimenti);
        JTabbedPane schedePrincipali = new JTabbedPane(SwingConstants.TOP);
        schedePrincipali.addTab("Home", home);
        schedePrincipali.addTab("Menu", creaMenu(conto, email, cellulare));
        schedePrincipali.addTab(
                "Pagamenti",
                new PagamentiPanel(pagamentiListener, home::aggiorna)
        );
        setContentPane(schedePrincipali);
        revalidate();
        repaint();
    }

    private JPanel creaMenu(Conto conto, String email, String cellulare) {
        JPanel pannelloMenu = new JPanel(new BorderLayout());
        JTabbedPane schedeMenu = new JTabbedPane(SwingConstants.TOP);
        Notifiche notifiche = new Notifiche();
        schedeMenu.addTab("Profilo", new Profilo(conto, email, cellulare));
        schedeMenu.addTab("Finanziamenti", new RichiestaAppuntamento(notifiche));
        schedeMenu.addTab("Notifiche", notifiche);
        pannelloMenu.add(schedeMenu, BorderLayout.CENTER);
        return pannelloMenu;
    }

    private static class RichiestaAppuntamento extends JPanel {
        private static final DateTimeFormatter FORMATO_APPUNTAMENTO =
                DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'alle' HH:mm", Locale.ITALIAN);

        RichiestaAppuntamento(Notifiche notifiche) {
            setLayout(new GridLayout(0, 1, 12, 12));
            setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

            add(new JLabel("Richiedi un appuntamento per parlare di finanziamenti."));
            add(new JLabel("Argomento:"));
            JComboBox<String> argomento = new JComboBox<>(
                    new String[]{"Prestito personale", "Mutuo", "Altro"}
            );
            add(argomento);

            JButton richiedi = new JButton("Richiedi appuntamento");
            richiedi.addActionListener(event -> {
                LocalDate giorno = LocalDate.now().plusDays(1);
                while (giorno.getDayOfWeek() == DayOfWeek.SATURDAY
                        || giorno.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    giorno = giorno.plusDays(1);
                }
                LocalDateTime appuntamento = LocalDateTime.of(giorno, LocalTime.of(10, 0));
                String data = appuntamento.format(FORMATO_APPUNTAMENTO);
                JOptionPane.showMessageDialog(
                        this,
                        "Richiesta per " + argomento.getSelectedItem()
                                + ". Data proposta: " + data,
                        "Appuntamento proposto",
                        JOptionPane.INFORMATION_MESSAGE
                );
                notifiche.aggiungiNotifica(
                        "Appuntamento richiesto: " + argomento.getSelectedItem()
                                + " - " + data + "."
                );
            });
            add(richiedi);
        }
    }

    private static class HomePanel extends JPanel {
        private static final DateTimeFormatter FORMATO_DATA =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        private final Conto conto;
        private final Movimenti movimenti;
        private final JLabel saldo = new JLabel();
        private final DefaultTableModel modello = new DefaultTableModel(
                new Object[]{"Movimenti", "Data", "Importo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        HomePanel(Conto conto, Movimenti movimenti) {
            this.conto = conto;
            this.movimenti = movimenti;
            setLayout(new BorderLayout(12, 12));
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            JPanel datiConto = new JPanel(new GridLayout(0, 2, 8, 8));
            datiConto.setBorder(BorderFactory.createTitledBorder("Informazioni conto"));
            datiConto.add(new JLabel("Intestatario:"));
            datiConto.add(new JLabel(conto.getNome() + " " + conto.getCognome()));
            datiConto.add(new JLabel("IBAN:"));
            datiConto.add(new JLabel(conto.getIBAN()));
            datiConto.add(new JLabel("Filiale:"));
            datiConto.add(new JLabel(conto.getFiliale()));
            datiConto.add(new JLabel("Saldo disponibile:"));
            datiConto.add(saldo);

            JTable tabellaMovimenti = new JTable(modello);
            tabellaMovimenti.setFillsViewportHeight(true);
            JPanel listaMovimenti = new JPanel(new BorderLayout());
            listaMovimenti.setBorder(BorderFactory.createTitledBorder("Tutti i movimenti"));
            listaMovimenti.add(new JScrollPane(tabellaMovimenti), BorderLayout.CENTER);

            add(datiConto, BorderLayout.NORTH);
            add(listaMovimenti, BorderLayout.CENTER);
            aggiorna();
        }

        void aggiorna() {
            saldo.setText(String.format("%.2f euro", conto.getSaldo()));
            modello.setRowCount(0);
            for (Transazione transazione : movimenti.getLista()) {
                modello.addRow(new Object[]{
                        transazione.getClass().getSimpleName().replace('_', ' '),
                        transazione.getData().format(FORMATO_DATA),
                        String.format("%.2f euro", transazione.getImporto())
                });
            }
        }
    }

    private static class PagamentiPanel extends JPanel {
        private final PagamentiOperations pagamentiListener;
        private final Runnable dopoPagamento;

        PagamentiPanel(PagamentiOperations pagamentiListener, Runnable dopoPagamento) {
            this.pagamentiListener = pagamentiListener;
            this.dopoPagamento = dopoPagamento;
            setLayout(new GridLayout(1, 1));

            JTabbedPane pagamenti = new JTabbedPane();
            pagamenti.addTab("Bonifico", creaBonifico());
            pagamenti.addTab("Ricarica prepagata", creaRicaricaPrepagata());
            pagamenti.addTab("Ricarica telefonica", creaRicaricaTelefonica());
            add(pagamenti);
        }

        private JPanel creaBonifico() {
            JTextField beneficiario = campo();
            JTextField iban = campo();
            JTextField importo = campo();
            JTextField causale = campo();
            JPanel pannello = nuovoModulo();
            aggiungiCampo(pannello, "Beneficiario", beneficiario);
            aggiungiCampo(pannello, "IBAN destinatario", iban);
            aggiungiCampo(pannello, "Importo (euro)", importo);
            aggiungiCampo(pannello, "Causale", causale);
            JButton invia = new JButton("Esegui bonifico");
            invia.addActionListener(event -> eseguiPagamento(() ->
                    pagamentiListener.bonifico(
                            beneficiario.getText().trim(), iban.getText().trim(),
                            leggiImporto(importo), causale.getText().trim()
                    )));
            aggiungiPulsante(pannello, invia);
            return pannello;
        }

        private JPanel creaRicaricaPrepagata() {
            JTextField carta = campo();
            JTextField intestatario = campo();
            JTextField importo = campo();
            JPanel pannello = nuovoModulo();
            aggiungiCampo(pannello, "ID carta", carta);
            aggiungiCampo(pannello, "Intestatario", intestatario);
            aggiungiCampo(pannello, "Importo (euro)", importo);
            JButton ricarica = new JButton("Esegui ricarica");
            ricarica.addActionListener(event -> eseguiPagamento(() ->
                    pagamentiListener.ricaricaPrepagata(
                            Integer.parseInt(carta.getText().trim()),
                            intestatario.getText().trim(),
                            leggiImporto(importo)
                    )));
            aggiungiPulsante(pannello, ricarica);
            return pannello;
        }

        private JPanel creaRicaricaTelefonica() {
            JTextField numero = campo();
            limitaAlleCifre(numero);
            JComboBox<Ricarica_Telefonica.Operatore> operatore =
                    new JComboBox<>(Ricarica_Telefonica.Operatore.values());
            JComboBox<Integer> importo = new JComboBox<>(new Integer[]{5, 10, 20, 50, 100});
            JPanel pannello = nuovoModulo();
            aggiungiCampo(pannello, "Numero telefonico", numero);
            pannello.add(new JLabel("Operatore"));
            pannello.add(operatore);
            pannello.add(new JLabel("Importo (euro)"));
            pannello.add(importo);
            JButton ricarica = new JButton("Esegui ricarica");
            ricarica.addActionListener(event -> eseguiPagamento(() -> {
                Ricarica_Telefonica.Operatore operatoreSelezionato =
                        (Ricarica_Telefonica.Operatore) operatore.getSelectedItem();
                float importoSelezionato = (Integer) importo.getSelectedItem();
                return pagamentiListener.ricaricaTelefonica(
                        numero.getText().trim(), operatoreSelezionato, importoSelezionato
                );
            }));
            aggiungiPulsante(pannello, ricarica);
            return pannello;
        }

        private JPanel nuovoModulo() {
            JPanel pannello = new JPanel(new GridLayout(0, 2, 8, 12));
            pannello.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
            return pannello;
        }

        private JTextField campo() {
            return new JTextField(20);
        }

        private void limitaAlleCifre(JTextField campo) {
            ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass bypass, int offset, String testo,
                                         AttributeSet attributi) throws BadLocationException {
                    if (testo.matches("[0-9]*")) {
                        super.insertString(bypass, offset, testo, attributi);
                    }
                }

                @Override
                public void replace(FilterBypass bypass, int offset, int lunghezza, String testo,
                                    AttributeSet attributi) throws BadLocationException {
                    if (testo.matches("[0-9]*")) {
                        super.replace(bypass, offset, lunghezza, testo, attributi);
                    }
                }
            });
        }

        private void aggiungiCampo(JPanel pannello, String etichetta, JTextField campo) {
            pannello.add(new JLabel(etichetta));
            pannello.add(campo);
        }

        private void aggiungiPulsante(JPanel pannello, JButton pulsante) {
            pannello.add(new JLabel());
            pannello.add(pulsante);
        }

        private float leggiImporto(JTextField campo) {
            return Float.parseFloat(campo.getText().trim().replace(',', '.'));
        }

        private void eseguiPagamento(Pagamento pagamento) {
            try {
                if (pagamento.esegui()) {
                    dopoPagamento.run();
                    JOptionPane.showMessageDialog(this, "Pagamento eseguito correttamente.");
                } else {
                    JOptionPane.showMessageDialog(
                            this, "Pagamento non eseguito. Controlla importo e saldo.",
                            "Pagamento non riuscito", JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(
                        this, "Inserisci un importo e un ID carta validi.",
                        "Dati non validi", JOptionPane.WARNING_MESSAGE
                );
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(
                        this, exception.getMessage(),
                        "Dati non validi", JOptionPane.WARNING_MESSAGE
                );
            } catch (IllegalStateException exception) {
                JOptionPane.showMessageDialog(
                        this, exception.getMessage(),
                        "Errore database", JOptionPane.ERROR_MESSAGE
                );
            }
        }

        @FunctionalInterface
        private interface Pagamento {
            boolean esegui();
        }
    }

    private static class Profilo extends JPanel {
        Profilo(Conto conto, String email, String cellulare) {
            setLayout(new GridLayout(0, 1, 8, 8));
            setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
            add(new JLabel("Profilo", JLabel.LEFT));
            add(new JLabel("Nome: " + conto.getNome() + " " + conto.getCognome()));
            add(new JLabel("Email: " + email));
            add(new JLabel("Cellulare: " + cellulare));
            add(new JLabel("Filiale: " + conto.getFiliale()));
            add(new JLabel("IBAN: " + conto.getIBAN()));
        }
    }

    private static class Notifiche extends JPanel {
        private final DefaultListModel<String> notifiche = new DefaultListModel<>();
        private final CardLayout contenutoLayout = new CardLayout();
        private final JPanel contenuto = new JPanel(contenutoLayout);

        Notifiche() {
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
            add(new JLabel("Notifiche", JLabel.LEFT), BorderLayout.NORTH);
            notifiche.addElement(
                    "Avviso banca: manutenzione ai bonifici il 2/12/2026 dalle 20:00 alle 23:59."
            );
            notifiche.addElement(
                    "Promemoria: verifica i limiti disponibili prima di effettuare un bonifico."
            );
            notifiche.addElement(
                    "Informativa: controlla regolarmente i movimenti del tuo conto nell'area personale."
            );
            notifiche.addElement(
                    "Avviso sicurezza: non condividere mai PIN e password con nessuno."
            );
            notifiche.addElement(
                    "Promemoria: conserva la ricevuta dei bonifici completati."
            );
            notifiche.addElement(
                    "Nuovo servizio: puoi richiedere un appuntamento per parlare di finanziamenti."
            );
            notifiche.addElement(
                    "Informativa: tieni aggiornati il tuo indirizzo email e il tuo numero di cellulare."
            );
            notifiche.addElement(
                    "Promemoria: verifica sempre l'IBAN del destinatario prima di confermare un bonifico."
            );
            contenuto.add(new JLabel("Nessuna notifica al momento.", JLabel.CENTER), "vuoto");
            contenuto.add(new JScrollPane(new JList<>(notifiche)), "lista");
            add(contenuto, BorderLayout.CENTER);
            mostraContenuto();
        }

        void aggiungiNotifica(String notifica) {
            notifiche.addElement(notifica);
            mostraContenuto();
        }

        private void mostraContenuto() {
            contenutoLayout.show(contenuto, notifiche.isEmpty() ? "vuoto" : "lista");
        }
    }

}
