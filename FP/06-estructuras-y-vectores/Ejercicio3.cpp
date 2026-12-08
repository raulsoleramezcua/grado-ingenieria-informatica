#include<iostream>
#include<string>
using namespace std;
int main()
{
    struct persona{
       string nombre;
       bool alergia;
    };
    char c;
    const int TMAX=100;
    persona nombres[TMAX];
    int t;
    string palergia[TMAX];
    int ta = 0;
    string psinalergia[TMAX];
    int ts = 0;

    cout<<"Introduce numero de personas: ";
    cin>>t;
    for(int i=0;i<t;i++){
        cout << "Datos persona " << i+1 << ": " << endl;
        cout<<"Nombre: ";
        getline(cin>>ws,nombres[i].nombre);
        cout<<" ¿Tiene alergia (S/N)?: ";
        cin >> c;
        if (c == 'S')
            nombres[i].alergia = true;
        else if(c =='S')
            cin>>palergia[i];
        else if(c =='N')
            nombres[i].alergia = false;
        else
        cin>>psinalergia[i];
    }
        for(int i=0;i<t;i++){
                cout<<"Personas con alergia: "<<endl;
                cout<<palergia[i]<<endl;
        }
        for(int i=0;i<t;i++){
            cout<<"Personas sin alergia: "<<endl;
            cout<<psinalergia[i]<<endl;
        }
return 0;

}
