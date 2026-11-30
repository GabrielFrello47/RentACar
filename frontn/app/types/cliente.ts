export class Cliente {

    constructor(

        public id: number | null,
        public nome: string,
        public cpf: string,
        public telefone: string,
        public email: string,
        // endereco: preenchido automaticamente pelo ViaCEP ao digitar o CEP
        public cep: string = "",
        public logradouro: string = "",
        public numero: string = "",
        public bairro: string = "",
        public cidade: string = "",
        public uf: string = "",

    ) { }
}

export interface ClienteFormProps {
    clienteExistente?: Cliente
}
