# 📦 Sistema de Gestão de Armazém

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-007396?style=for-the-badge&logo=java&logoColor=white)
![Status](https://img.shields.io/badge/Status-Conclu%C3%ADdo-2ea44f?style=for-the-badge)

Aplicação desktop em **Java** e **JavaFX** para controle de estoque, logística de separação e gestão de pedidos em armazéns. Projeto desenvolvido para a disciplina de **Programação 2** (Engenharia da Computação — CESUPA, Prof. Pedro Girotto), com foco em arquitetura orientada a objetos totalmente desacoplada da interface gráfica.

---

## ✨ Funcionalidades

| Perfil | Recursos disponíveis |
| :--- | :--- |
| **Gerente do Armazém** | Cadastrar armazéns (endereço e capacidade máxima em kg), gerenciar produtos (**Alimentos**, **Bebidas** e **Eletrônicos**), registrar reabastecimentos, acompanhar alertas visuais de estoque mínimo/validade vencida e salvar alterações. |
| **Cliente** | Visualizar armazéns cadastrados, consultar produtos válidos em estoque, montar pedidos com cálculo automático do valor total e do tempo estimado de separação, e finalizar compras com baixa automática no estoque. |

### Regras de Negócio Aplicadas
* **Taxas dinâmicas por produto:** manuseio de `2%` (Alimento), `3%` (Bebida) e `5%` (Eletrônico), além de taxa de embalagem especial de `R$ 4,00/un.` para itens que implementam `Fragil` (Bebidas e Eletrônicos).
* **Integridade de estoque e capacidade:** validação nos construtores e métodos `set`, bloqueio de operações que ultrapassem o limite de peso (kg) do armazém e ocultação automática de perecíveis vencidos para clientes.
* **Persistência local:** gravação e carregamento de usuários, armazéns, produtos e pedidos em `dados_armazem.dat`.

---

## 🏗️ Arquitetura e Conceitos de POO

A camada de domínio (`src/`) não possui dependências do pacote `javafx`, ficando isolada da interface e dos controladores (`src/ui/`):

* **Herança multinível e classes abstratas:** `Usuario` → `Cliente` / `GerenteArmazem`; `Produto` → `Eletronico` e `ProdutoPerecivel` → `Alimento` / `Bebida`.
* **Polimorfismo:** sobrescrita de `calcularTaxaManuseio()` e `exibirDetalhes()`, além de sobrecarga em `reabastecer(...)` para atualização de validade em perecíveis.
* **Interfaces:** `Fragil`, `GerenciavelEstoque` e `Persistivel`.
* **Composição e Agregação:** `Armazem` compõe `Endereco` e agrega `Produto`; `Pedido` compõe `ItemPedido` e referencia `Cliente` e `Armazem`.

```text
ProjetoGirotto2semestre/
├── src/
│   ├── ui/                  # Telas JavaFX, diálogos, controllers e DemoData
│   └── *.java               # Modelo de domínio, interfaces e RepositorioSistema
├── resources/styles/        # Tema visual (flat-green-white.css)
├── dados_armazem.dat        # Base de dados persistida
├── rodar.bat                # Script de execução (Windows)
└── rodar.sh                 # Script de execução (Linux/macOS)
```

---

## 🚀 Como Executar

### Pré-requisitos
* **JDK** instalado e configurado no `PATH`
* **JavaFX SDK** configurado conforme o script de execução

### Passos

1. Clone o repositório:
   ```bash
   git clone <url-do-repositorio>
   cd ProjetoGirotto2semestre
   ```

2. Execute o script correspondente ao seu sistema operacional:
   * **Windows:**
     ```cmd
     rodar.bat
     ```
   * **Linux / macOS:**
     ```bash
     chmod +x rodar.sh
     ./rodar.sh
     ```

---

## 👥 Integrantes

* **Matheus Tupiassu**
* **Rodrigo Martins**
* **Raimundo Bilorio**
