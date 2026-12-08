.data

.text
j inicio
mcd:
    addi sp,sp,-4
    sw ra,0(sp)
    rem a0,a2,a1
    bne zero,a0,recur
    mv a0,a1
    j finrecur
    
recur:
    mv a2,a1
    mv a1,a0
    call mcd
    
finrecur:
    lw ra,0(sp)
    addi sp,sp,4
    ret
inicio:
    li a7,1
    li a1,24
    li a2,36
    call mcd
    ecall
    li a7,10
    ecall