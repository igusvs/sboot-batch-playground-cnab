package com.springbatch.batch;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Date;

public record Transacao(

    Long id,
    Integer tipo,
    Date data,
    BigDecimal valor,
    String cpf,
    Time hora,
    String donoLoja,
    String nomeLog){

}
