#include<iostream>
using namespace std;
int main()
{
    const int TMAX=50;
    int t;
    float v[TMAX];
    do{
    cout<<"Introduce tamaño del vector(Entre 0 y "<<TMAX<<endl;
    cin>>t;
    }while(t<=0||t>TMAX);
    for(int i=0;i<t;i++)
    {
        cout<<"Introduce un elemento: ";
        cin>>v[i];
    }
    float maximo = v[0];
    for (int i = 1; i < t; i++)   {
       if(v[i] > maximo)
          maximo = v[i];
    }
    cout<<maximo<<endl;
    return 0;
}
