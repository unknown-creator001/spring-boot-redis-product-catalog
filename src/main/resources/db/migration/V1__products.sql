create table product(sku varchar(32) primary key, name varchar(100) not null, price numeric(12,2) not null check(price>=0));
insert into product values ('BOOK-01','Java workbook',20.00),('BOOK-02','Algorithms workbook',25.00),('PEN-01','Learning pen',2.50);
