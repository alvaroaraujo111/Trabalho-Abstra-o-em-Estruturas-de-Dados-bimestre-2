import java.util.*;
import java.util.regex.Pattern;

public class aero {
static class Passageiro {
        String nome;
        int idade;
        String cpf;   // armazenamos com string
        String email;

        public Passageiro(String nome, int idade, String cpf, String email) {
            this.nome = nome;
            this.idade = idade;
            this.cpf = cpf;
            this.email = email;
        }

        @Override
        public String toString() {
            return nome + " (idade: " + idade + ", CPF: " + cpf + ", email: " + email + ")";
        }
    }

    static class Reserva {
        Passageiro passageiro;
        String numeroVoo; // referência ao voo (4 dígitos)
        Date timestamp;   // momento da reserva

        public Reserva(Passageiro p, String numeroVoo) {
            this.passageiro = p;
            this.numeroVoo = numeroVoo;
            this.timestamp = new Date();
        }

        @Override
        public String toString() {
            return passageiro.nome + " | CPF: " + passageiro.cpf + " | Voo: " + numeroVoo + " | Hora: " + timestamp;
        }
    }

    static class Voo {
        String numero; // 4 dígitos
        String origem;
        String destino;
        String horarioPartida;
        String horarioChegada;
        int capacidadeMax;

        // reservas pendentes ( modelo de fila)
        Queue<Reserva> filaReservas = new LinkedList<>();
        // passageiros confirmados ( usando lista)
        List<Passageiro> passageirosConfirmados = new ArrayList<>();
        // usando pilha de check-ins
        Stack<Passageiro> pilhaCheckIn = new Stack<>();

        public Voo(String numero, String origem, String destino, String horarioPartida, String horarioChegada, int capacidadeMax) {
            this.numero = numero;
            this.origem = origem;
            this.destino = destino;
            this.horarioPartida = horarioPartida;
            this.horarioChegada = horarioChegada;
            this.capacidadeMax = capacidadeMax;
        }

        public boolean temVagas() {
            return passageirosConfirmados.size() < capacidadeMax;
        }

        public boolean estaCheio() {
            return passageirosConfirmados.size() >= capacidadeMax;
        }

        @Override
        public String toString() {
            return "Voo " + numero + " | " + origem + " -> " + destino + " | Partida: " + horarioPartida +
                    " | Chegada: " + horarioChegada + " | Capacidade: " + capacidadeMax +
                    " | Confirmados: " + passageirosConfirmados.size() +
                    " | Pendentes: " + filaReservas.size();
        }
    }

    /* ----- Utilitários de validação ----- */
    private static boolean validarNumeroVoo(String num) {
        return num != null && num.matches("\\d{4}");
    }

    private static boolean validarCPF(String cpf) {
        return cpf != null && cpf.matches("\\d{11}");
    }

    private static boolean validarEmail(String email) {
        if (email == null) return false;
        // regex simples para e-mail; suficiente para validação básica
        String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailRegex, email);
    }

    /* ----- Dados do sistema ----- */
    static List<Voo> listaVoos = new ArrayList<>();

    /* SENHA PRA ADM (em um sistema real: não fazer assim) */
    static final String SENHA_ADMIN = "admin123";

    /* ----- Funções auxiliares para buscar voo por número ----- */
    private static Voo buscarVoo(String numero) {
        for (Voo v : listaVoos) if (v.numero.equals(numero)) return v;
        return null;
    }

    /* ----- Menu e operações ----- */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== SISTEMA DE CONTROLE DE AEROPORTO ===");

        // populamos alguns voos iniciais
        inicializarVoosExemplo();

        boolean sair = false;
        while (!sair) {
            mostrarMenu();
            System.out.print("Escolha uma opção: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1":
                    listarVoosDisponiveis();
                    break;
                case "2":
                    realizarReserva(sc);
                    break;
                case "3":
                    realizarCheckIn(sc);
                    break;
                case "4":
                    adminProcessarReservas(sc);
                    break;
                case "5":
                    mostrarVoosComReservasPendentes();
                    break;
                case "6":
                    mostrarVoosCheios();
                    break;
                case "7":
                    cadastrarVoo(sc);
                    break;
                case "8":
                    mostrarPilhaCheckIn(sc);
                    break;
                    case "9":
                    System.out.println("\n  AVISO IMPORTANTE ");
                    System.out.println("Lembre-se de QUE OPCOES QUATRO CINCO SEIS E OITO SAO PARA ADMINISTRADORES.");
                case "0":
                    System.out.println("Saindo... obrigado!");
                    sair = true;
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
            System.out.println();
        }

        sc.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1 - Ver voos disponíveis (com vagas)");
        System.out.println("2 - Reservar voo (fila de pendentes)");
        System.out.println("3 - Realizar check-in (apenas para reservas confirmadas)");
        System.out.println("4 - Administrador: Processamento de reservas");
        System.out.println("5 - Mostrar voos com reservas pendentes");
        System.out.println("6 - Mostrar voos cheios");
        System.out.println("7 - Cadastrar novo voo");
        System.out.println("8 - Exibição de check-in de um voo");
        System.out.println("9 - AVISO");
        System.out.println("0 - Sair");
    }
    private static void inicializarVoosExemplo() {
        // voos com números válidos (4 dígitos)
        listaVoos.add(new Voo("2904", "São Paulo", "Rio de Janeiro", "08:00", "09:10", 3));
        listaVoos.add(new Voo("1001", "Brasília", "Salvador", "10:30", "12:45", 2));
        listaVoos.add(new Voo("4321", "Fortaleza", "Recife", "14:00", "15:00", 1));
        listaVoos.add(new Voo("4328", "Piaui", "xique x", "15:00", "16:00", 1));
    }

    private static void listarVoosDisponiveis() {
        System.out.println("\nVoos disponíveis (ainda possuem vagas):");
        boolean achou = false;
        for (Voo v : listaVoos) {
            if (v.temVagas()) {
                System.out.println(v);
                achou = true;
            }
        }
        if (!achou) System.out.println("Nenhum voo com vagas no momento.");
    }

    private static void realizarReserva(Scanner sc) {
        System.out.println("\n=== Reserva de Voo ===");
        System.out.print("Informe o número do voo (4 dígitos): ");
        String numVoo = sc.nextLine().trim();
        if (!validarNumeroVoo(numVoo)) {
            System.out.println("Número do voo inválido. Deve conter exatamente 4 dígitos.");
            return;
        }
        Voo voo = buscarVoo(numVoo);
        if (voo == null) {
            System.out.println("Voo não encontrado.");
            return;
        }
        System.out.print("Nome do passageiro: ");
        String nome = sc.nextLine().trim();
        System.out.print("Idade: ");
        int idade;
        try {
            idade = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Idade inválida.");
            return;
        }
        System.out.print("CPF (apenas dígitos, 11 caracteres): ");
        String cpf = sc.nextLine().trim();
        if (!validarCPF(cpf)) {
            System.out.println("CPF inválido. Deve ter 11 dígitos numéricos.");
            return;
        }
        System.out.print("E-mail: ");
        String email = sc.nextLine().trim();
        if (!validarEmail(email)) {
            System.out.println("E-mail inválido.");
            return;
        }

        Passageiro p = new Passageiro(nome, idade, cpf, email);
        Reserva r = new Reserva(p, numVoo);
        voo.filaReservas.add(r);
        System.out.println("Reserva registrada e colocada na fila de pendentes do voo " + numVoo + ".");
    }

    private static void adminProcessarReservas(Scanner sc) {
        System.out.println("\n=== Acesso Administrativo: Processar Reservas ===");
        System.out.print("Senha do administrador: ");
        String senha = sc.nextLine();
        if (!SENHA_ADMIN.equals(senha)) {
            System.out.println("Senha incorreta. Acesso negado.");
            return;
        }

        // Mostrar voos que têm reservas pendentes
        List<Voo> comPendentes = new ArrayList<>();
        for (Voo v : listaVoos) if (!v.filaReservas.isEmpty()) comPendentes.add(v);

        if (comPendentes.isEmpty()) {
            System.out.println("Não há reservas pendentes no momento.");
            return;
        }

        System.out.println("Voos com reservas pendentes:");
        for (Voo v : comPendentes) System.out.println(v);

        System.out.print("Informe o número do voo que deseja processar: ");
        String numVoo = sc.nextLine().trim();
        if (!validarNumeroVoo(numVoo)) {
            System.out.println("Número de voo inválido.");
            return;
        }
        Voo voo = buscarVoo(numVoo);
        if (voo == null) {
            System.out.println("Voo não encontrado.");
            return;
        }
        if (voo.filaReservas.isEmpty()) {
            System.out.println("Esse voo não tem reservas pendentes.");
            return;
        }

        System.out.println("Processando fila do voo " + numVoo + ". Capacidade máxima: " + voo.capacidadeMax +
                " | Confirmados atualmente: " + voo.passageirosConfirmados.size());
        while (!voo.filaReservas.isEmpty()) {
            if (voo.estaCheio()) {
                System.out.println("Voo atingiu capacidade máxima. Restantes na fila permanecerão pendentes.");
                break;
            }
            Reserva r = voo.filaReservas.peek(); // ver próximo sem remover ainda
            System.out.println("\nPróxima reserva pendente:");
            System.out.println(r);
            System.out.print("Deseja CONFIRMAR esta reserva? (S/N) ");
            String resp = sc.nextLine().trim().toUpperCase();
            if (resp.equals("S") || resp.equals("SIM")) {
                // confirmar
                Reserva confirmada = voo.filaReservas.poll(); // remove da fila
                voo.passageirosConfirmados.add(confirmada.passageiro);
                System.out.println("Reserva confirmada para " + confirmada.passageiro.nome + ".");
            } else {
                // opção: rejeitar/remover ou deixar na fila? Vamos perguntar:
                System.out.print("Deseja REJEITAR (remover) esta reserva? (S/N) ");
                String r2 = sc.nextLine().trim().toUpperCase();
                if (r2.equals("S") || r2.equals("SIM")) {
                    Reserva removida = voo.filaReservas.poll();
                    System.out.println("Reserva removida: " + removida.passageiro.nome);
                } else {
                    System.out.println("Mantendo reserva na fila (passará para próximo processamento).");
                    break; // parar processamento deste voo por enquanto
                }
            }
        }
        System.out.println("Processamento concluído para o voo " + numVoo + ".");
    }

    private static void realizarCheckIn(Scanner sc) {
        System.out.println("\n=== Check-in ===");
        System.out.print("Número do voo (4 dígitos): ");
        String numVoo = sc.nextLine().trim();
        if (!validarNumeroVoo(numVoo)) {
            System.out.println("Número de voo inválido.");
            return;
        }
        Voo voo = buscarVoo(numVoo);
        if (voo == null) {
            System.out.println("Voo não encontrado.");
            return;
        }
        System.out.print("CPF do passageiro (11 dígitos): ");
        String cpf = sc.nextLine().trim();
        if (!validarCPF(cpf)) {
            System.out.println("CPF inválido.");
            return;
        }

        // verificar se CPF está na lista de passageiros confirmados
        Passageiro pEncontrado = null;
        for (Passageiro p : voo.passageirosConfirmados) {
            if (p.cpf.equals(cpf)) {
                pEncontrado = p;
                break;
            }
        }

        if (pEncontrado == null) {
            System.out.println("Passageiro não encontrado entre os confirmados para esse voo. Faça a reserva e aguarde confirmação antes do check-in.");
            return;
        }

        // verificar se já fez check-in (pilha) 
        if (voo.pilhaCheckIn.contains(pEncontrado)) {
            System.out.println("Este passageiro já realizou check-in neste voo.");
            return;
        }

        // push na pilha
        voo.pilhaCheckIn.push(pEncontrado);
        System.out.println("Check-in realizado com sucesso para " + pEncontrado.nome + ". Posição na pilha (topo recente).");
    }

    private static void mostrarVoosComReservasPendentes() {
        System.out.println("\nVoos com reservas pendentes:");
        boolean achou = false;
        for (Voo v : listaVoos) {
            if (!v.filaReservas.isEmpty()) {
                System.out.println(v);
                // opcional: listar algumas reservas
                for (Reserva r : v.filaReservas) {
                    System.out.println("  - " + r);
                }
                achou = true;
            }
        }
        if (!achou) System.out.println("Nenhum voo com reservas pendentes.");
    }

    private static void mostrarVoosCheios() {
        System.out.println("\nVoos cheios:");
        boolean achou = false;
        for (Voo v : listaVoos) {
            if (v.estaCheio()) {
                System.out.println(v);
                achou = true;
            }
        }
        if (!achou) System.out.println("Nenhum voo está cheio no momento.");
    }

    private static void cadastrarVoo(Scanner sc) {
        System.out.println("\n=== Cadastrar Novo Voo ===");
        System.out.print("Número do voo (4 dígitos): ");
        String numero = sc.nextLine().trim();
        if (!validarNumeroVoo(numero)) {
            System.out.println("Número de voo inválido. Deve ter 4 dígitos.");
            return;
        }
        if (buscarVoo(numero) != null) {
            System.out.println("Já existe um voo com esse número.");
            return;
        }
        System.out.print("Origem: ");
        String origem = sc.nextLine().trim();
        System.out.print("Destino: ");
        String destino = sc.nextLine().trim();
        System.out.print("Horário de partida (ex: 08:00): ");
        String partida = sc.nextLine().trim();
        System.out.print("Horário de chegada (ex: 09:10): ");
        String chegada = sc.nextLine().trim();
        System.out.print("Capacidade máxima de passageiros (número inteiro): ");
        int cap;
        try {
            cap = Integer.parseInt(sc.nextLine().trim());
            if (cap <= 0) {
                System.out.println("Capacidade inválida.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida para capacidade.");
            return;
        }
        Voo novo = new Voo(numero, origem, destino, partida, chegada, cap);
        listaVoos.add(novo);
        System.out.println("Voo cadastrado com sucesso: " + novo);
    }

    private static void mostrarPilhaCheckIn(Scanner sc) {
        System.out.println("\n=== Mostrar pilha de check-in de um voo ===");
        System.out.print("Número do voo (4 dígitos): ");
        String numVoo = sc.nextLine().trim();
        if (!validarNumeroVoo(numVoo)) {
            System.out.println("Número de voo inválido.");
            return;
        }
        Voo voo = buscarVoo(numVoo);
        if (voo == null) {
            System.out.println("Voo não encontrado.");
            return;
        }
        if (voo.pilhaCheckIn.isEmpty()) {
            System.out.println("Nenhum passageiro fez check-in neste voo ainda.");
            return;
        }
        System.out.println("Pilha de check-in (topo primeiro):");
        // imprimimos do topo ao fundo sem alterar a pilha!
        ListIterator<Passageiro> it = voo.pilhaCheckIn.listIterator(voo.pilhaCheckIn.size());
        while (it.hasPrevious()) {
            Passageiro p = it.previous();
            System.out.println(" - " + p); 
            }
        }
    }


