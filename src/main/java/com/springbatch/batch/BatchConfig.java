package com.springbatch.batch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.Range;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    private final JobRepository jobRepository;

    public BatchConfig(
                       JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }


    @Bean
    Job job(Step step){

        return new JobBuilder("jobTeste", jobRepository)
                .start(step)
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    Step step(ItemReader<TransacaoCnab> itemReader,
              ItemProcessor<TransacaoCnab, Transacao> itemProcessor,
              ItemWriter<Transacao> itemWriter){

        return new StepBuilder("stepTeste", jobRepository)
                .<TransacaoCnab, Transacao>chunk(10)
                .reader(itemReader)
                .processor(itemProcessor)
                .writer(itemWriter)
                .build();

    }

    @Bean
    JdbcBatchItemWriter<Transacao> writer (DataSource dataSource){
        return new JdbcBatchItemWriterBuilder<Transacao>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO TRANSACAO(tipo, data, valor, cpf, cartao, hora, dono_loja, nome_loja)
                        values ( :tipo, :data, :valor, :cpf, :hora, :donoLoja, :nomeLoja
                        """)
                .beanMapped()
                .build();
    }


    @Bean
    FlatFileItemReader<TransacaoCnab> reader(){
        return new FlatFileItemReaderBuilder<TransacaoCnab>()
                .name("readerCnab")
                .resource(new FileSystemResource("files/CNAB.txt"))
                .fixedLength()
                .columns(
                        new Range(1, 1), new Range(2, 9),
                        new Range(10, 19), new Range(20, 30),
                        new Range(31, 42), new Range(43, 48),
                        new Range(49, 62), new Range(63, 80)
                )
                .names(
                        "tipo", "data", "valor", "cpf",
                        "cartao", "hora", "donoLoja", "nomeLoja"
                )
                .targetType(TransacaoCnab.class)
                .build();
    }

    @Bean
    ItemProcessor<TransacaoCnab, Transacao> processor (){
        return item -> {
            return new Transacao(
                    null, item.tipo(), null, item.valor(), item.cpf(), item.hora(), item.donoLoja().trim(), item.nomeLog().trim()
            );
        };
    }
}
