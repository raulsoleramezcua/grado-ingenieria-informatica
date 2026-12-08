#include<iostream>
using namespace std;
int main()
{
    char caracter;
    do{
        cout<<"Intruduce caracter: ";
        cin>>caracter;
        if(caracter=='a'||caracter=='e'||caracter=='i'||caracter=='o'||caracter=='u'){
            cout<<"es una vocal minuscula"<<endl;
        }else{
            cout<<"no es una vocal minuscula"<<endl;
        }
    }while(caracter!= '+' && caracter!= '-');
    return 0;
}
