import { explain, prepareJava } from './java-runner';

const MAIN = (body: string) => `public class Main {\n  public static void main(String[] args) {\n    ${body}\n  }\n}`;

describe('prepareJava', () => {
  it('evita el fallo de TeaVM con %% solo en líneas con formato', () => {
    expect(prepareJava(MAIN('System.out.printf("IVA (19%%): $%,.2f%n", iva);'))).toContain('"IVA (19%1$%): $%,.2f%n"');
    expect(prepareJava(MAIN('System.out.println("100%%");'))).toContain('println("100%%")');
  });

  it('agrega el lanzador al final, sin mover las líneas del estudiante', () => {
    const code = MAIN('int x = 1;');
    const prepared = prepareJava(code);
    expect(prepared.startsWith(code)).toBe(true);
    expect(prepared).toContain('Main.main(args)');
  });

  it('no agrega el lanzador si no hay una clase Main', () => {
    const code = 'public class Calculadora { public static void main(String[] args) {} }';
    expect(prepareJava(code)).toBe(code);
  });
});

describe('explain', () => {
  it('traduce las fallas de WebAssembly a excepciones de Java', () => {
    expect(explain('array element access out of bounds')).toContain('ArrayIndexOutOfBoundsException');
    expect(explain("Main.java:3: ';' expected\n")).toBe("Main.java:3: ';' expected");
  });
});
