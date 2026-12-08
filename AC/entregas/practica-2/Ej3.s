.data
s1: .string "\n"
.text
j inicio
divide:
    addi sp,sp,-8
    sw ra,0(sp)
    sw a3,4(sp)
    rem a0,a0,a2
    addi a3,a3,-1
    blt a3,zero,recur
    j finrecur
    recur:
        li a7,1
        ecall
        la t0,s1
        lw a0,0(t0)
        li a7,10
        ecall
        lw a0,4(sp)
        addi a0,a0,-1
        call divide
    finrecur:
    lw ra,0(sp)
    addi sp,sp,8
    ret
inicio:
    li a0,6    #parametro de la funcion
    li a2,2    #para dividir entre 2
    li a3,6    #contador de la funcion
    call divide
    li a7,10
    ecall