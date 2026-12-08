#include <iostream>

using namespace std;
int main()
{
    float nota1,nota2,nota3,notapracticas,notateoria,notaparticipacion; //Declaración de variables

    cout <<"Introduce el valor de la nota de prácticas: ";
    cin>> nota1;
    cout<<"Introduce el valor de la nota de teoría";
    cin>>nota2;
    cout <<"Introduce el valor de la nota de participación";
    cin>> nota3;
    notapracticas = nota1*0.3;
    notateoria = nota2*0.6;
    notaparticipacion = nota3*0.1;
    cout<<"La nota de teoría es"<<notateoria;
    cout<<"La nota de Prácticas es"<< notapracticas;
    cout<<"La nota de Participación es"<<notaparticipacion;
        cout<<"La nota final es"<<(notapracticas+notateoria+notaparticipacion);
}
