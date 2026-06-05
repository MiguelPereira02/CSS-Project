# Grupo 32 - Martim Cardoso nº61876, Miguel Mota nº61878, Miguel Pereira nº61798

# Lógica do projeto

- Um produto só pode ter um restaurante, para evitar que ao alterar um produto este não seja alterado noutro restaurante.

- O objeto `Delivery` é criado para indicar um Courier a um order, em que a horaIn e a horaOut não são postas. Estas horas assumimos que vão ser utilizadas na próxima fase do projeto para fazer set, pois um courier pode aceitar um pedido e ainda se ter de deslocar para receber o pedido.

- A eliminação de um produto do menu de um restaurante recorre a um *soft-delete* caso o produto já faça parte de encomendas passadas (para manter o histórico de transações e este ainda pode ser adicionado por outro restaurante ou até adicionado ao mesmo futuramente), ou a um *hard-delete* caso nunca tenha sido pedido.

- Na criação de uma encomenda, é feito um cálculo dinâmico do custo total associado e é também verificada a disponibilidade de todos os produtos do pedido.

- Uma encomenda não pode retroceder de estado, nem ser cancelada caso o seu estado já se encontre num nível de preparação ou superior. Adicionalmente, uma nova encomenda apenas pode ser criada se o restaurante associado se encontrar no estado "Aberto".

- A entrega (*Delivery*) só pode ser atribuída e criada se a encomenda se encontrar estritamente pronta (*READY*) e, simultaneamente, o estafeta (*Courier*) selecionado tem de estar marcado como disponível.

- Todos os restaurantes criados têm de possuir um NIF único em todo o sistema (sem duplicações) e estritamente constituído por 9 dígitos.

- O pedido é criado sem metodo de pagamento mas este depois é adicionado quando se processa o mesmo, o tipo de metodo de pagamento encontra-se no Enum PaymentType (MBWAY,CARD,CASH) e para um pedido avançar para preparo este tem de obrigatoriamente estar pago (verificaçoes feitas no service).

- O estado de uma encomenda ao passar para READY é atribuido automaticamente um Courier, passando assim o estado da encomenda automaticamente para DELIVERING.

- Foi apenas implementado as novas camada de negócio e não foram criados casos de uso para as mesmas, pois foi perguntado na aula TP e o professor confirmou que não era necessário a implementação do caso de uso.

- Foi utilizado o ficheiro seeder para os videos de entrega das fases para facilitar a instanciação de dados na aplicação.

# Link para os videos:
# Fase 1 -> https://youtu.be/IGJBBV2m84g 
# Fase 2:
# ThymeLeaf -> https://youtu.be/fWuJKAbG4Oo
# JavaFX -> https://youtu.be/TopW-tuQRSs 
# Fase 3 -> https://youtu.be/SIyJWO4IWaA 