.data

.text
j inicio
secuencia:
    addi sp,sp,-4
    sw ra,0(sp)
    ecall
    addi a0,a0,-1
    blt zero,a0,recur
    j finrecur
    
recur:
    call secuencia
    
finrecur:
    lw ra,0(sp)
    addi sp,sp,4
    ret
inicio:
    li a7,1
    li a0,7
    call secuencia
    li a7,10
    ecall
    