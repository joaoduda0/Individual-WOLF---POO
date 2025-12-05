Funcionalidade: Realizar Empréstimo de Livro
  Como um administrador da biblioteca
  Quero registrar o empréstimo de um livro para um membro
  Para que o sistema mantenha o controle do acervo e disponibilidade

  Cenário: Empréstimo realizado com sucesso
    Dado que o livro com ISBN "123" está cadastrado e disponível
    E que o membro com ID 1 está cadastrado e sem pendências
    Quando solicito o registro do empréstimo do livro "123" para o membro 1
    Então o empréstimo deve ser realizado com sucesso
    E o status do livro "123" deve mudar para indisponível

  Cenário: Tentativa de empréstimo de livro indisponível
    Dado que o livro com ISBN "456" já está emprestado
    Quando solicito o registro do empréstimo do livro "456" para o membro 1
    Então o sistema deve impedir o empréstimo
    E devo ver uma mensagem de erro informando que o livro não está disponível