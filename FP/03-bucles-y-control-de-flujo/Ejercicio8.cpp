#include<iostream>
using namespace std;
int main()
{
    int x,y,aux;
    do{
        cout<<"Introduce un numero: ";
        cin>>x;
    }while(x<=0);
    do{
        cout<<"Introduce un numero: ";
        cin>>y;
    }while(y<=0);
    if(y>x){
        aux=x;
        x=y;
        y=aux;
    }
    while(x%y!=0){
        x=y;
        y=x%y;
    }
    cout<<x%y;
    return 0;
}
