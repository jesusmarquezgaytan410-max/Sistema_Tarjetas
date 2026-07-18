package Sistema_Tarjetas;

import java.util.*;

// ===================== INTERFACES =====================

interface IComunes {
    void consultar();
    void bloquear();
    void desbloquear();
    void reportarRobo();
    void comprar(double monto);
}

interface IDebito {
    void retirar(double monto);
    void transferir(double monto, String cuentaDestino);
    void depositar(double monto);
}

interface ICredito {
    void pagar(double monto);
    void extender(double monto);
    void cobrarAnualidad();
}

// ===================== CLASE ABSTRACTA =====================

abstract class Tarjeta implements IComunes {

    protected enum Estado { ACTIVA, BLOQUEADA, ROBADA }

    protected String titular;
    protected String numero;      // 16 dígitos
    protected String clave;       // 18 dígitos
    protected String nip;         // 4 dígitos, PIN
    protected String banco;
    protected String expiracion;
    protected String cvv;
    protected double saldo = 0;
    protected Estado estado = Estado.ACTIVA;
    protected List<String> movimientos = new ArrayList<>();

    protected static final Random RANDOM = new Random();
    private static final Set<String> NUMEROS_USADOS = new HashSet<>();

    public Tarjeta(String titular, String nip, String banco) {
        this.titular = titular;
        this.nip = nip;
        this.banco = banco;
        this.numero = generarNumeroUnico();
        this.clave = generarClave();
        this.expiracion = generarExpiracion();
        this.cvv = generarCVV();
    }

    private String generarNumeroUnico() {
        String candidato;
        do {
            candidato = generarNumero();
        } while (NUMEROS_USADOS.contains(candidato));
        NUMEROS_USADOS.add(candidato);
        return candidato;
    }

    private String generarNumero() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private String generarClave() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 18; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private String generarExpiracion() {
        int mes = RANDOM.nextInt(12) + 1;
        int anio = 26 + RANDOM.nextInt(5);
        return String.format("%02d/%02d", mes, anio);
    }

    private String generarCVV() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    abstract void verMovimientos();
    abstract void verInfoTarjeta();

    public String getTitular() { return titular; }
    public String getNumero() { return numero; }
    public Estado getEstado() { return estado; }

    protected String claveEnmascarada() {
        return "*".repeat(clave.length());
    }

    protected String cvvEnmascarado() {
        return "*".repeat(cvv.length());
    }

    public boolean validarClave(String claveIngresada) {
        return this.clave.equals(claveIngresada);
    }

    public boolean validarNip(String nipIngresado) {
        return this.nip.equals(nipIngresado);
    }

    @Override
    public void consultar() {
        System.out.println("Saldo actual: $" + saldo);
        System.out.println("Estado: " + estadoTexto());
    }

    @Override
    public void bloquear() {
        if (estado == Estado.ROBADA) {
            System.out.println("La tarjeta ya está reportada como robada.");
        } else if (estado == Estado.BLOQUEADA) {
            System.out.println("La tarjeta ya está bloqueada.");
        } else {
            estado = Estado.BLOQUEADA;
            System.out.println("Tarjeta bloqueada.");
        }
    }

    @Override
    public void desbloquear() {
        if (estado == Estado.ROBADA) {
            System.out.println("No se puede desbloquear: la tarjeta fue reportada como ROBADA. "
                    + "Debe solicitarse una tarjeta de reemplazo.");
        } else if (estado == Estado.ACTIVA) {
            System.out.println("La tarjeta ya está activa.");
        } else {
            estado = Estado.ACTIVA;
            System.out.println("Tarjeta desbloqueada.");
        }
    }

    @Override
    public void reportarRobo() {
        estado = Estado.ROBADA;
        movimientos.add("REPORTE DE ROBO - Tarjeta bloqueada automaticamente.");
        System.out.println("Robo reportado. La tarjeta ha sido bloqueada permanentemente.");
    }

    protected boolean validarActiva() {
        if (estado == Estado.BLOQUEADA) {
            System.out.println("Operacion no permitida: la tarjeta esta bloqueada.");
            return false;
        }
        if (estado == Estado.ROBADA) {
            System.out.println("Operacion no permitida: la tarjeta fue reportada como robada.");
            return false;
        }
        return true;
    }

    protected boolean validarMontoPositivo(double monto) {
        if (monto <= 0) {
            System.out.println("Operacion invalida: el monto debe ser mayor a 0.");
            return false;
        }
        return true;
    }

    protected String estadoTexto() {
        return switch (estado) {
            case ACTIVA -> "Activa";
            case BLOQUEADA -> "Bloqueada";
            case ROBADA -> "Robada";
        };
    }
}

// ===================== TARJETA DE CRÉDITO =====================

class TarjetaCredito extends Tarjeta implements ICredito {
    private int f_pago;
    private double credito;
    private double anualidad;
    private double deuda = 0;

    public TarjetaCredito(String titular, String nip, String banco, int f_pago, double credito) {
        super(titular, nip, banco);
        this.f_pago = f_pago;
        this.credito = credito;
        this.anualidad = 300 + RANDOM.nextInt(1200);
    }

    @Override
    void verMovimientos() {
        System.out.println("--- Movimientos (Credito) ---");
        if (movimientos.isEmpty()) System.out.println("Sin movimientos.");
        for (String m : movimientos) System.out.println(m);
    }

    @Override
    void verInfoTarjeta() {
        System.out.println("--- Informacion Tarjeta de Credito ---");
        System.out.println("Titular: " + titular);
        System.out.println("Numero: " + numero);
        System.out.println("Clave: " + claveEnmascarada()); 
        System.out.println("Banco: " + banco);
        System.out.println("Expiración: " + expiracion);
        System.out.println("CVV: " + cvvEnmascarado());
        System.out.println("Fecha de pago: dia " + f_pago);
        System.out.println("Límite de crédito: $" + credito);
        System.out.println("Anualidad: $" + anualidad);
        System.out.println("Deuda actual: $" + deuda);
        System.out.println("Estado: " + estadoTexto());
    }

    @Override
    public void consultar() {
        System.out.println("Deuda actual: $" + deuda);
        System.out.println("Credito disponible: $" + (credito - deuda));
        System.out.println("Limite de credito: $" + credito);
        System.out.println("Estado: " + estadoTexto());
    }

    @Override
    public void comprar(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (deuda + monto <= credito) {
            deuda += monto;
            movimientos.add("Compra por $" + monto);
            System.out.println("Compra realizada por $" + monto);
        } else {
            movimientos.add("Compra RECHAZADA por $" + monto + " (excede limite de credito)");
            System.out.println("Compra rechazada: excede el limite de credito.");
        }
    }

    @Override
    public void pagar(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (monto > deuda) {
            System.out.println("El pago excede la deuda actual. Deuda actual: $" + deuda);
            return;
        }
        deuda -= monto;
        movimientos.add("Pago realizado por $" + monto);
        System.out.println("Pago aplicado. Deuda restante: $" + deuda);
    }

    @Override
    public void extender(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        credito += monto;
        movimientos.add("Extension de credito por $" + monto);
        System.out.println("Nuevo limite de credito: $" + credito);
    }

    @Override
    public void cobrarAnualidad() {
        if (!validarActiva()) return;
        if (deuda + anualidad > credito) {
            System.out.println("No se puede cobrar la anualidad: dejaria la deuda ($"
                    + (deuda + anualidad) + ") por encima del limite de credito ($" + credito + ").");
            return;
        }
        deuda += anualidad;
        movimientos.add("Cobro de anualidad por $" + anualidad);
        System.out.println("Anualidad cobrada. Deuda actual: $" + deuda);
    }
}

// ===================== TARJETA DE DÉBITO =====================

class TarjetaDebito extends Tarjeta implements IDebito {
    private double limite_r_cant = 10000;
    private double limite_d_cant = 20000;

    public TarjetaDebito(String titular, String nip, String banco) {
        super(titular, nip, banco);
    }

    @Override
    void verMovimientos() {
        System.out.println("--- Movimientos (Debito) ---");
        if (movimientos.isEmpty()) System.out.println("Sin movimientos.");
        for (String m : movimientos) System.out.println(m);
    }

    @Override
    void verInfoTarjeta() {
        System.out.println("--- Informacion Tarjeta de Debito ---");
        System.out.println("Titular: " + titular);
        System.out.println("Numero: " + numero);
        System.out.println("Clave: " + claveEnmascarada()); 
        System.out.println("Banco: " + banco);
        System.out.println("Expiracion: " + expiracion);
        System.out.println("CVV: " + cvvEnmascarado());
        System.out.println("Saldo: $" + saldo);
        System.out.println("Limite de retiro: $" + limite_r_cant);
        System.out.println("Limite de deposito: $" + limite_d_cant);
        System.out.println("Estado: " + estadoTexto());
    }

    @Override
    public void retirar(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (monto > limite_r_cant) {
            movimientos.add("Retiro RECHAZADO por $" + monto + " (excede limite de retiro)");
            System.out.println("Retiro rechazado: excede el limite de retiro ($" + limite_r_cant + ")");
            return;
        }
        if (monto > saldo) {
            movimientos.add("Retiro RECHAZADO por $" + monto + " (fondos insuficientes)");
            System.out.println("Retiro rechazado: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Retiro por $" + monto);
        System.out.println("Retiro exitoso. Saldo restante: $" + saldo);
    }

    @Override
    public void transferir(double monto, String cuentaDestino) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (cuentaDestino == null || !cuentaDestino.matches("\\d{18}")) {
            System.out.println("Transferencia rechazada: la cuenta destino debe tener 18 digitos numericos (CLABE).");
            return;
        }
        if (monto > saldo) {
            movimientos.add("Transferencia RECHAZADA de $" + monto + " (fondos insuficientes)");
            System.out.println("Transferencia rechazada: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Transferencia de $" + monto + " a cuenta " + cuentaDestino);
        System.out.println("Transferencia exitosa. Saldo restante: $" + saldo);
    }

    @Override
    public void depositar(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (monto > limite_d_cant) {
            movimientos.add("Deposito RECHAZADO por $" + monto + " (excede limite de deposito)");
            System.out.println("Deposito rechazado: excede el limite de deposito ($" + limite_d_cant + ")");
            return;
        }
        saldo += monto;
        movimientos.add("Deposito por $" + monto);
        System.out.println("Deposito exitoso. Saldo actual: $" + saldo);
    }

    @Override
    public void comprar(double monto) {
        if (!validarActiva()) return;
        if (!validarMontoPositivo(monto)) return;
        if (monto > saldo) {
            movimientos.add("Compra RECHAZADA por $" + monto + " (fondos insuficientes)");
            System.out.println("Compra rechazada: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Compra por $" + monto);
        System.out.println("Compra realizada. Saldo restante: $" + saldo);
    }
}

// ===================== PROGRAMA PRINCIPAL =====================

public class SistemaTarjetas {
    private static Scanner sc = new Scanner(System.in);
    private static List<Tarjeta> tarjeton = new ArrayList<>();

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1) Crear tarjeta (C/D)");
            System.out.println("2) Tarjeton");
            System.out.println("3) Eliminar tarjeta");
            System.out.println("0) Salir");
            System.out.print("Opcion: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> crearTarjeta();
                case 2 -> menuTarjeton();
                case 3 -> eliminarTarjeta();
                case 0 -> System.out.println("adios papu...");
                default -> System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private static void crearTarjeta() {
        System.out.println("\n--- Crear tarjeta ---");
        System.out.println("1) Credito");
        System.out.println("2) Debito");
        System.out.print("Tipo: ");
        int tipo = leerEntero();

        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo invalido.");
            return;
        }

        String titular;
        do {
            System.out.print("Titular: ");
            titular = sc.nextLine().trim();
            if (titular.isEmpty()) System.out.println("El titular no puede estar vacio.");
        } while (titular.isEmpty());

        String nip;
        do {
            System.out.print("NIP (4 digitos): ");
            nip = sc.nextLine().trim();
            if (!nip.matches("\\d{4}")) System.out.println("El NIP debe ser exactamente 4 digitos numericos.");
        } while (!nip.matches("\\d{4}"));

        String banco;
        do {
            System.out.print("Banco: ");
            banco = sc.nextLine().trim();
            if (banco.isEmpty()) System.out.println("El banco no puede estar vacio.");
        } while (banco.isEmpty());

        if (tipo == 1) {
            int fpago;
            do {
                System.out.print("Fecha de pago, dia del mes (1-31): ");
                fpago = leerEntero();
                if (fpago < 1 || fpago > 31) System.out.println("Dia invalido, debe estar entre 1 y 31.");
            } while (fpago < 1 || fpago > 31);

            double credito;
            do {
                System.out.print("Limite de credito (mayor a 0): ");
                credito = leerDouble();
                if (credito <= 0) System.out.println("El limite de credito debe ser mayor a 0.");
            } while (credito <= 0);

            TarjetaCredito tc = new TarjetaCredito(titular, nip, banco, fpago, credito);
            tarjeton.add(tc);
            System.out.println("Tarjeta de credito creada con exito.");
        } else {
            TarjetaDebito td = new TarjetaDebito(titular, nip, banco);
            tarjeton.add(td);
            System.out.println("Tarjeta de debito creada con exito.");
        }
    }

    private static void menuTarjeton() {
        if (tarjeton.isEmpty()) {
            System.out.println("No hay tarjetas registradas.");
            return;
        }

        System.out.println("\n--- Tarjeton ---");
        for (int i = 0; i < tarjeton.size(); i++) {
            Tarjeta t = tarjeton.get(i);
            String tipo = (t instanceof TarjetaCredito) ? "Credito" : "Debito";
            System.out.println((i + 1) + ") " + t.getTitular() + " - " + tipo + " - " + t.getNumero()
                    + " - " + t.getEstado());
        }
        System.out.print("Selecciona una tarjeta (0 para regresar): ");
        int idx = leerEntero();
        if (idx == 0) return;
        if (idx < 1 || idx > tarjeton.size()) {
            System.out.println("Seleccion invalida.");
            return;
        }

        Tarjeta t = tarjeton.get(idx - 1);

        if (!autenticarClave(t)) return;

        menuOperaciones(t);
    }

    private static void eliminarTarjeta() {
        if (tarjeton.isEmpty()) {
            System.out.println("No hay tarjetas registradas.");
            return;
        }

        System.out.println("\n--- Eliminar tarjeta ---");
        for (int i = 0; i < tarjeton.size(); i++) {
            Tarjeta t = tarjeton.get(i);
            String tipo = (t instanceof TarjetaCredito) ? "Credito" : "Debito";
            System.out.println((i + 1) + ") " + t.getTitular() + " - " + tipo + " - " + t.getNumero());
        }
        System.out.print("Selecciona la tarjeta a eliminar (0 para cancelar): ");
        int idx = leerEntero();
        if (idx == 0) return;
        if (idx < 1 || idx > tarjeton.size()) {
            System.out.println("Seleccion invalida.");
            return;
        }

        Tarjeta t = tarjeton.remove(idx - 1);
        System.out.println("Tarjeta de " + t.getTitular() + " eliminada correctamente.");
    }

    private static boolean autenticarClave(Tarjeta t) {
        for (int intento = 1; intento <= 3; intento++) {
            System.out.print("Ingresa la clave de acceso: ");
            String claveIngresada = sc.nextLine();
            if (t.validarClave(claveIngresada)) {
                return true;
            }
            System.out.println("Clave incorrecta. Intento " + intento + " de 3.");
        }
        System.out.println("Numero maximo de intentos alcanzado. Acceso denegado.");
        return false;
    }

    private static boolean autenticarNip(Tarjeta t) {
        for (int intento = 1; intento <= 3; intento++) {
            System.out.print("Ingresa tu NIP: ");
            String nipIngresado = sc.nextLine();
            if (t.validarNip(nipIngresado)) {
                return true;
            }
            System.out.println("NIP incorrecto. Intento " + intento + " de 3.");
        }
        System.out.println("Numero maximo de intentos alcanzado. Operacion cancelada.");
        return false;
    }

    private static void menuOperaciones(Tarjeta t) {
        int opcion;
        do {
            System.out.println("\n--- Operaciones ---");
            if (t instanceof TarjetaDebito) {
                System.out.println("1) Retirar");
                System.out.println("2) Transferir");
                System.out.println("3) Depositar");
            } else if (t instanceof TarjetaCredito) {
                System.out.println("1) Pagar");
                System.out.println("2) Extender credito");
                System.out.println("3) Cobrar anualidad");
            }
            System.out.println("4) Consultar");
            System.out.println("5) Bloquear");
            System.out.println("6) Desbloquear");
            System.out.println("7) Reportar robo");
            System.out.println("8) Comprar");
            System.out.println("9) Ver movimientos");
            System.out.println("10) Ver info de tarjeta");
            System.out.println("0) Regresar");
            System.out.print("Opcion: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> {
                    if (!autenticarNip(t)) break;
                    if (t instanceof TarjetaDebito td) {
                        System.out.print("Monto a retirar: ");
                        td.retirar(leerDouble());
                    } else if (t instanceof TarjetaCredito tc) {
                        System.out.print("Monto a pagar: ");
                        tc.pagar(leerDouble());
                    }
                }
                case 2 -> {
                    if (t instanceof TarjetaDebito td) {
              
                        if (!autenticarNip(t)) break;
                        System.out.print("Monto a transferir: ");
                        double monto = leerDouble();
                        System.out.print("Cuenta destino (Clabe, 18 digitos): ");
                        String cuenta = sc.nextLine();
                        td.transferir(monto, cuenta);
                    } else if (t instanceof TarjetaCredito tc) {
           
                        System.out.print("Monto a extender: ");
                        tc.extender(leerDouble());
                    }
                }
                case 3 -> {
                    if (t instanceof TarjetaDebito td) {
        
                        if (!autenticarNip(t)) break;
                        System.out.print("Monto a depositar: ");
                        td.depositar(leerDouble());
                    } else if (t instanceof TarjetaCredito tc) {
      
                        tc.cobrarAnualidad();
                    }
                }
                case 4 -> t.consultar();
                case 5 -> t.bloquear();
                case 6 -> t.desbloquear();
                case 7 -> {
                 
                    if (autenticarNip(t)) t.reportarRobo();
                }
                case 8 -> {
                    if (!autenticarNip(t)) break;
                    System.out.print("Monto de la compra: ");
                    t.comprar(leerDouble());
                }
                case 9 -> t.verMovimientos();
                case 10 -> t.verInfoTarjeta();
                case 0 -> System.out.println("Regresando...");
                default -> System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private static int leerEntero() {
        while (!sc.hasNextInt()) {
            System.out.print("Ingresa un numero valido: ");
            sc.next();
        }
        int valor = sc.nextInt();
        sc.nextLine();
        return valor;
    }

    private static double leerDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Ingresa un numero valido: ");
            sc.next();
        }
        double valor = sc.nextDouble();
        sc.nextLine();
        return valor;
    }
}
