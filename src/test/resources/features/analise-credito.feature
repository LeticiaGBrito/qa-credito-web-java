# language: pt

@bdd @credito
Funcionalidade: Analise de credito

  Como solicitante de credito
  Quero realizar uma solicitacao
  Para conhecer o resultado da analise

  @api
  Esquema do Cenário: BDD01 - Validar analise de credito pela API
    Dado uma solicitacao com idade <idade>, renda "<renda>" e credito "<credito>"
    Quando envio a solicitacao pela API
    Então o resultado deve ser "<status>"
    E o motivo deve ser "<motivo>"

    Exemplos:
      | idade | renda   | credito  | status    | motivo                                  |
      | 30    | 3000.00 | 10000.00 | APROVADO  |                                         |
      | 17    | 3000.00 | 10000.00 | REPROVADO | Solicitante deve ter pelo menos 18 anos. |

  @web
  Esquema do Cenário: BDD02 - Validar analise de credito pela interface Web
    Dado uma solicitacao com idade <idade>, renda "<renda>" e credito "<credito>"
    Quando envio a solicitacao pela interface Web
    Então o resultado deve ser "<status>"
    E o motivo deve ser "<motivo>"

    Exemplos:
      | idade | renda   | credito  | status    | motivo                                  |
      | 30    | 3000.00 | 10000.00 | APROVADO  |                                         |
      | 17    | 3000.00 | 10000.00 | REPROVADO | Solicitante deve ter pelo menos 18 anos. |